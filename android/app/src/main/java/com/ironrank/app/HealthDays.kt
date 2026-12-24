package com.ironrank.app

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/**
 * Conti sui dati di Health Connect, senza Android dentro (così si provano da soli: HealthDaysTest).
 *
 * Samsung Health scrive i passi del giorno in un record solo, dalle 00:00 alle 23:59, e ne aggiorna il totale.
 * Se si chiede il totale "fino ad adesso", Health Connect conta solo la parte di record già trascorsa
 * (alle 18 tre quarti dei passi). Quel record va quindi preso intero.
 */
object HealthDays {

    data class Rec(val day: LocalDate, val start: Instant, val end: Instant, val value: Double)

    private val LONG: Duration = Duration.ofHours(12)

    /** Totale dei giorni che hanno un record "di tutto il giorno". Se ce n'è più d'uno vale il più alto: non si sommano mai. */
    fun wholeDay(recs: List<Rec>): Map<LocalDate, Double> =
        recs.filter { it.value > 0 && Duration.between(it.start, it.end) >= LONG }
            .groupBy { it.day }
            .mapValues { (_, l) -> l.maxOf { it.value } }

    /** Passi: il totale del giorno di Samsung, poi la somma dei soli dati Samsung, poi quella di tutte le app. */
    fun steps(whole: Double?, samsung: Long?, all: Long?): Long? =
        whole?.let { Math.round(it) } ?: samsung?.takeIf { it > 0 } ?: all

    /** kcal attive: quelle scritte come attive oppure totali − basali, la più alta. */
    fun activeKcal(active: Double, total: Double, basal: Double): Double =
        maxOf(active, if (total > 0 && basal > 0) total - basal else 0.0)
}
