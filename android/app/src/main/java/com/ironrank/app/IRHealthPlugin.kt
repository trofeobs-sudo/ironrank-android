package com.ironrank.app

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.aggregate.AggregateMetric
import androidx.health.connect.client.aggregate.AggregationResult
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.BasalMetabolicRateRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.metadata.DataOrigin
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.reflect.KClass

/**
 * Samsung Health tramite Health Connect: passi, minuti di esercizio e kcal attive
 * di oggi e degli ultimi 7 giorni. Dal JS: window.IronRankNative.healthConnect() / healthRead(giorni).
 */
@CapacitorPlugin(name = "IRHealth")
class IRHealthPlugin : Plugin() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var launcher: ActivityResultLauncher<Set<String>>? = null
    private var pending: PluginCall? = null

    private val pSteps = HealthPermission.getReadPermission(StepsRecord::class)
    private val pKcal = HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class)
    private val pEx = HealthPermission.getReadPermission(ExerciseSessionRecord::class)
    // 1.2.0: Samsung Health scrive in Health Connect le calorie TOTALI (e il metabolismo basale), non quelle attive:
    // le kcal attive si ricavano come totali − basali.
    private val pTot = HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class)
    private val pBmr = HealthPermission.getReadPermission(BasalMetabolicRateRecord::class)
    private val perms = setOf(pSteps, pKcal, pEx, pTot, pBmr)

    private fun prefs() = context.getSharedPreferences("IRNativePrivate", android.content.Context.MODE_PRIVATE)

    override fun load() {
        launcher = activity.registerForActivityResult(
            PermissionController.createRequestPermissionResultContract()
        ) { _ ->
            val c = pending
            pending = null
            if (c != null) {
                scope.launch {
                    try {
                        val g = HealthConnectClient.getOrCreate(context).permissionController.getGrantedPermissions()
                        if (g.contains(pSteps)) readDays(c, g, 7)
                        else c.reject("Permesso non concesso", "denied")
                    } catch (e: Exception) {
                        c.reject(e.message ?: "errore", "errore")
                    }
                }
            }
        }
    }

    private fun sdkOk(call: PluginCall, openStore: Boolean): Boolean {
        val st = HealthConnectClient.getSdkStatus(context)
        if (st == HealthConnectClient.SDK_AVAILABLE) return true
        if (st == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED) {
            if (openStore) {
                try {
                    val i = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"))
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(i)
                } catch (_: Exception) {
                }
            }
            call.reject("Health Connect da installare o aggiornare", "aggiorna")
        } else {
            call.reject("Health Connect non disponibile", "assente")
        }
        return false
    }

    /** Una richiesta di permesso alla volta: quella rimasta in attesa riceve comunque una risposta. */
    private fun ask(call: PluginCall) {
        pending?.reject("Richiesta sostituita", "errore")
        pending = call
    }

    /** Chiede i permessi (solo la prima volta) e legge i dati. */
    @PluginMethod
    fun connect(call: PluginCall) {
        if (!sdkOk(call, true)) return
        scope.launch {
            try {
                val g = HealthConnectClient.getOrCreate(context).permissionController.getGrantedPermissions()
                if (g.containsAll(perms)) readDays(call, g, 7)
                else {
                    prefs().edit().putBoolean("hcAsk2", true).apply()
                    ask(call)
                    launcher?.launch(perms) ?: call.reject("Permessi non disponibili", "errore")
                }
            } catch (e: Exception) {
                call.reject(e.message ?: "errore", "errore")
            }
        }
    }

    /** Legge senza chiedere nulla: se manca il permesso risponde con errore "no". */
    @PluginMethod
    fun read(call: PluginCall) {
        if (!sdkOk(call, false)) return
        scope.launch {
            try {
                val g = HealthConnectClient.getOrCreate(context).permissionController.getGrantedPermissions()
                if (!g.contains(pSteps)) call.reject("Non collegato", "no")
                else if (!g.containsAll(perms) && !prefs().getBoolean("hcAsk2", false) && launcher != null) {
                    // già collegato con una versione precedente: chiede una volta sola i permessi nuovi (calorie totali e basali)
                    prefs().edit().putBoolean("hcAsk2", true).apply()
                    ask(call)
                    launcher?.launch(perms)
                } else readDays(call, g, (call.getInt("giorni") ?: 7).coerceIn(1, 7))
            } catch (e: Exception) {
                call.reject(e.message ?: "errore", "errore")
            }
        }
    }

    /** Una lettura che non riesce non deve far perdere le altre: risponde null. */
    private suspend fun <T> safe(f: suspend () -> T): T? = try {
        f()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("IRHealth", "lettura non riuscita", e)
        null
    }

    private suspend fun group(
        client: HealthConnectClient, metrics: Set<AggregateMetric<*>>, from: LocalDate, to: LocalDateTime, origin: Set<DataOrigin> = emptySet()
    ): Map<LocalDate, AggregationResult> =
        if (metrics.isEmpty()) emptyMap()
        else client.aggregateGroupByPeriod(
            AggregateGroupByPeriodRequest(
                metrics = metrics,
                timeRangeFilter = TimeRangeFilter.between(from.atStartOfDay(), to),
                timeRangeSlicer = Period.ofDays(1),
                dataOriginFilter = origin
            )
        ).associate { it.startTime.toLocalDate() to it.result }

    /** I record scritti da Samsung Health, dal più recente (al massimo 5 pagine). */
    private suspend fun <T : Record> samsungRecords(client: HealthConnectClient, type: KClass<T>, from: LocalDate, to: LocalDateTime): List<T> {
        val out = mutableListOf<T>()
        var token: String? = null
        for (i in 0 until 5) {
            val r = client.readRecords(
                ReadRecordsRequest(
                    recordType = type,
                    timeRangeFilter = TimeRangeFilter.between(from.atStartOfDay(), to),
                    dataOriginFilter = SAMSUNG,
                    ascendingOrder = false,
                    pageSize = 1000,
                    pageToken = token
                )
            )
            out.addAll(r.records)
            token = r.pageToken
            if (token.isNullOrEmpty()) break
        }
        return out
    }

    private fun rec(start: Instant, zone: ZoneOffset?, end: Instant, v: Double) =
        HealthDays.Rec(start.atZone(zone ?: ZoneId.systemDefault()).toLocalDate(), start, end, v)

    /**
     * Risponde {passi, minuti, kcal, giorni:{aaaa-mm-gg:{…}}, fino, parziale}.
     * fino = quando Samsung Health ha scritto gli ultimi passi di oggi (ms); parziale = qualche lettura non è riuscita.
     */
    private fun readDays(call: PluginCall, granted: Set<String>, n: Int) {
        scope.launch(Dispatchers.Default) {
            try {
                val out = withTimeout(TIMEOUT) { days(granted, n) }
                if (out == null) call.reject("Health Connect non risponde", "lettura") else call.resolve(out)
            } catch (e: TimeoutCancellationException) {
                call.reject("Health Connect non risponde", "lettura")
            } catch (e: Exception) {
                call.reject(e.message ?: "errore", "errore")
            }
        }
    }

    private suspend fun days(granted: Set<String>, n: Int): JSObject? = coroutineScope {
        val client = HealthConnectClient.getOrCreate(context)
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        val from = today.minusDays(n - 1L)
        val end = today.plusDays(1).atStartOfDay()

        // Fino a mezzanotte: il record di Samsung copre tutto il giorno e tagliato ad adesso darebbe meno passi.
        val whole = mutableSetOf<AggregateMetric<*>>(StepsRecord.COUNT_TOTAL)
        if (granted.contains(pKcal)) whole.add(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL)
        if (granted.contains(pEx)) whole.add(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL)
        // Fino ad adesso: Health Connect riempie le ore vuote con le basali, comprese quelle che devono ancora venire.
        val soFar = mutableSetOf<AggregateMetric<*>>()
        if (granted.contains(pTot)) soFar.add(TotalCaloriesBurnedRecord.ENERGY_TOTAL)
        if (granted.contains(pBmr)) soFar.add(BasalMetabolicRateRecord.BASAL_CALORIES_TOTAL)

        // Tutte insieme, non una dopo l'altra
        val aAll = async { safe { group(client, whole, from, end) } }
        val aNow = async { safe { group(client, soFar, from, now) } }
        val aSam = async { safe { group(client, setOf(StepsRecord.COUNT_TOTAL), from, end, SAMSUNG) } }
        val aStep = async { safe { samsungRecords(client, StepsRecord::class, from, end) } }
        val aTot = async { if (granted.contains(pTot)) safe { samsungRecords(client, TotalCaloriesBurnedRecord::class, from, end) } else emptyList() }

        val all = aAll.await()
        val cal = aNow.await()
        val sam = aSam.await()
        val stepRecs = aStep.await()
        val totRecs = aTot.await()
        if (all == null && sam == null && stepRecs == null) return@coroutineScope null

        val stepDay = HealthDays.wholeDay(stepRecs.orEmpty().map { rec(it.startTime, it.startZoneOffset, it.endTime, it.count.toDouble()) })
        val totDay = HealthDays.wholeDay(totRecs.orEmpty().map { rec(it.startTime, it.startZoneOffset, it.endTime, it.energy.inKilocalories) })

        val days = JSObject()
        val out = JSObject()
        for (i in 0 until n) {
            val d = from.plusDays(i.toLong())
            val a = all?.get(d)
            val c = cal?.get(d)
            val o = JSObject()
            // Se manca una delle letture Samsung il totale di tutte le app può essere sbagliato: meglio lasciare il numero di prima.
            val samOk = stepDay.containsKey(d) || (sam != null && stepRecs != null)
            if (samOk) HealthDays.steps(stepDay[d], sam?.get(d)?.get(StepsRecord.COUNT_TOTAL), a?.get(StepsRecord.COUNT_TOTAL))?.let { o.put("passi", it) }
            a?.get(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL)?.let { o.put("minuti", it.toMinutes()) }
            val act = a?.get(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL)?.inKilocalories ?: 0.0
            val tot = totDay[d] ?: c?.get(TotalCaloriesBurnedRecord.ENERGY_TOTAL)?.inKilocalories ?: 0.0
            val bmr = c?.get(BasalMetabolicRateRecord.BASAL_CALORIES_TOTAL)?.inKilocalories ?: 0.0
            // Senza una delle due letture le calorie verrebbero più basse o stimate: si riprova dopo.
            if (all != null && cal != null && totRecs != null) {
                val kcal = HealthDays.activeKcal(act, tot, bmr)
                if (kcal >= 1) o.put("kcal", Math.round(kcal))
                if (tot > 0) o.put("kcalTot", Math.round(tot))
                if (bmr > 0) o.put("kcalBmr", Math.round(bmr))
            }
            if (o.length() == 0) continue
            days.put(d.toString(), o)
            if (d == today) for (k in arrayOf("passi", "minuti", "kcal")) if (o.has(k)) out.put(k, o.getLong(k))
        }
        out.put("giorni", days)
        stepRecs?.filter { rec(it.startTime, it.startZoneOffset, it.endTime, 0.0).day == today }
            ?.maxOfOrNull { it.metadata.lastModifiedTime.toEpochMilli() }?.let { out.put("fino", it) }
        if (all == null || cal == null || sam == null || stepRecs == null || totRecs == null) out.put("parziale", true)
        out
    }

    override fun handleOnDestroy() {
        scope.cancel()
        super.handleOnDestroy()
    }

    companion object {
        private val SAMSUNG = setOf(DataOrigin("com.sec.android.app.shealth"))
        private const val TIMEOUT = 10_000L
    }
}
