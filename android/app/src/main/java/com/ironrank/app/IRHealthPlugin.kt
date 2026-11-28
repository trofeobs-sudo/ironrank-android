package com.ironrank.app

import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.aggregate.AggregateMetric
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.BasalMetabolicRateRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId

/**
 * Samsung Health tramite Health Connect: passi, minuti di esercizio e kcal attive
 * di oggi e degli ultimi 7 giorni. Dal JS: window.IronRankNative.healthConnect() / healthRead().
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
                        if (g.contains(pSteps)) readDays(c, g)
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

    /** Chiede i permessi (solo la prima volta) e legge i dati. */
    @PluginMethod
    fun connect(call: PluginCall) {
        if (!sdkOk(call, true)) return
        scope.launch {
            try {
                val g = HealthConnectClient.getOrCreate(context).permissionController.getGrantedPermissions()
                if (g.containsAll(perms)) readDays(call, g)
                else {
                    prefs().edit().putBoolean("hcAsk2", true).apply()
                    pending = call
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
                    pending = call
                    launcher?.launch(perms)
                } else readDays(call, g)
            } catch (e: Exception) {
                call.reject(e.message ?: "errore", "errore")
            }
        }
    }

    private fun readDays(call: PluginCall, granted: Set<String>) {
        scope.launch {
            try {
                val client = HealthConnectClient.getOrCreate(context)
                val today = LocalDate.now(ZoneId.systemDefault())
                val metrics = mutableSetOf<AggregateMetric<*>>(StepsRecord.COUNT_TOTAL)
                if (granted.contains(pKcal)) metrics.add(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL)
                if (granted.contains(pEx)) metrics.add(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL)
                if (granted.contains(pTot)) metrics.add(TotalCaloriesBurnedRecord.ENERGY_TOTAL)
                if (granted.contains(pBmr)) metrics.add(BasalMetabolicRateRecord.BASAL_CALORIES_TOTAL)
                val res = client.aggregateGroupByPeriod(
                    AggregateGroupByPeriodRequest(
                        metrics = metrics,
                        timeRangeFilter = TimeRangeFilter.between(
                            today.minusDays(6).atStartOfDay(),
                            LocalDateTime.now() // oggi fino ad adesso: così le kcal basali di oggi non contano le ore che devono ancora venire
                        ),
                        timeRangeSlicer = Period.ofDays(1)
                    )
                )
                val days = JSObject()
                val out = JSObject()
                for (r in res) {
                    val o = JSObject()
                    r.result[StepsRecord.COUNT_TOTAL]?.let { o.put("passi", it) }
                    val act = r.result[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories ?: 0.0
                    val tot = r.result[TotalCaloriesBurnedRecord.ENERGY_TOTAL]?.inKilocalories ?: 0.0
                    val bmr = r.result[BasalMetabolicRateRecord.BASAL_CALORIES_TOTAL]?.inKilocalories ?: 0.0
                    val fromTot = if (tot > 0 && bmr > 0) tot - bmr else 0.0
                    val kcal = maxOf(act, fromTot)
                    if (kcal >= 1) o.put("kcal", Math.round(kcal))
                    if (tot > 0) o.put("kcalTot", Math.round(tot))
                    if (bmr > 0) o.put("kcalBmr", Math.round(bmr))
                    r.result[ExerciseSessionRecord.EXERCISE_DURATION_TOTAL]?.let { o.put("minuti", it.toMinutes()) }
                    val d = r.startTime.toLocalDate()
                    days.put(d.toString(), o)
                    if (d == today) {
                        if (o.has("passi")) out.put("passi", o.getLong("passi"))
                        if (o.has("minuti")) out.put("minuti", o.getLong("minuti"))
                        if (o.has("kcal")) out.put("kcal", o.getLong("kcal"))
                    }
                }
                out.put("giorni", days)
                call.resolve(out)
            } catch (e: Exception) {
                call.reject(e.message ?: "errore", "errore")
            }
        }
    }
}
