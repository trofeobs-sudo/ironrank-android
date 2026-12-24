package com.ironrank.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class HealthDaysTest {
    private val d = LocalDate.of(2026, 12, 23)
    private fun rec(from: String, to: String, v: Double, day: LocalDate = d) =
        HealthDays.Rec(day, Instant.parse("${day}T$from:00Z"), Instant.parse("${day}T$to:00Z"), v)

    @Test fun recordDiTuttoIlGiornoIntero() =
        assertEquals(mapOf(d to 3400.0), HealthDays.wholeDay(listOf(rec("00:00", "23:59", 3400.0))))

    @Test fun recordBreviNonSiSommanoAlTotale() =
        assertEquals(mapOf(d to 8261.0), HealthDays.wholeDay(listOf(rec("00:00", "23:59", 8261.0), rec("10:00", "10:01", 90.0))))

    @Test fun soloRecordBrevi() = assertEquals(emptyMap<LocalDate, Double>(), HealthDays.wholeDay(listOf(rec("10:00", "10:30", 900.0))))

    @Test fun ogniGiornoIlSuo() {
        val p = d.minusDays(1)
        assertEquals(mapOf(d to 10.0, p to 20.0), HealthDays.wholeDay(listOf(rec("00:00", "23:59", 10.0), rec("00:00", "23:59", 20.0, p))))
    }

    @Test fun ordineDellePrecedenze() {
        assertEquals(3400L, HealthDays.steps(3400.0, 2447L, 5000L))
        assertEquals(2447L, HealthDays.steps(null, 2447L, 5000L))
        assertEquals(5000L, HealthDays.steps(null, 0L, 5000L))
        assertEquals(5000L, HealthDays.steps(null, null, 5000L))
        assertNull(HealthDays.steps(null, null, null))
    }

    @Test fun calorieAttive() {
        assertEquals(500.0, HealthDays.activeKcal(0.0, 2000.0, 1500.0), 0.0)
        assertEquals(600.0, HealthDays.activeKcal(600.0, 2000.0, 1500.0), 0.0)
        assertEquals(0.0, HealthDays.activeKcal(0.0, 1200.0, 1500.0), 0.0)
        assertEquals(0.0, HealthDays.activeKcal(0.0, 1200.0, 0.0), 0.0)
    }
}
