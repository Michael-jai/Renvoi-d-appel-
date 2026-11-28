package com.michael.renvoiappel.domain

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Plage horaire pendant laquelle un renvoi est actif.
 *
 * [days] sont les jours où la plage COMMENCE. Si [end] est avant ou égal à [start],
 * la plage se termine le lendemain (ex. 18:00 → 08:00).
 */
data class Schedule(
    val id: Int,
    val type: ForwardingType,
    val number: String,
    val delay: Int = MmiCodeBuilder.DEFAULT_DELAY,
    val start: LocalTime,
    val end: LocalTime,
    val days: Set<DayOfWeek>,
    val enabled: Boolean = true,
) {
    /** Durée de la plage en minutes (1440 si début = fin). */
    val durationMinutes: Long
        get() {
            val diff = (end.toSecondOfDay() - start.toSecondOfDay()) / 60
            return if (diff <= 0) diff + 1440L else diff.toLong()
        }

    private fun windowsAround(now: LocalDateTime): List<Pair<LocalDateTime, LocalDateTime>> =
        (-1L..8L).mapNotNull { offset ->
            val date = now.toLocalDate().plusDays(offset)
            if (date.dayOfWeek !in days) null
            else {
                val s = date.atTime(start)
                s to s.plusMinutes(durationMinutes)
            }
        }

    /** Vrai si [now] tombe dans une plage. */
    fun isActiveAt(now: LocalDateTime): Boolean =
        enabled && windowsAround(now).any { (s, e) -> !now.isBefore(s) && now.isBefore(e) }

    /** Prochain changement après [now] : (heure, true = activer / false = désactiver). */
    fun nextTransition(now: LocalDateTime): Pair<LocalDateTime, Boolean>? {
        if (!enabled || days.isEmpty()) return null
        return windowsAround(now)
            .flatMap { (s, e) -> listOf(s to true, e to false) }
            .filter { it.first.isAfter(now) }
            .minByOrNull { it.first }
    }

    fun encode(): String = listOf(
        id, type.name, number, delay, start.toSecondOfDay() / 60, end.toSecondOfDay() / 60,
        days.sorted().joinToString("") { it.value.toString() }, if (enabled) 1 else 0,
    ).joinToString(";")

    companion object {
        fun decode(line: String): Schedule? = runCatching {
            val p = line.split(";")
            Schedule(
                id = p[0].toInt(),
                type = ForwardingType.valueOf(p[1]),
                number = p[2],
                delay = p[3].toInt(),
                start = LocalTime.ofSecondOfDay(p[4].toLong() * 60),
                end = LocalTime.ofSecondOfDay(p[5].toLong() * 60),
                days = p[6].map { DayOfWeek.of(it.digitToInt()) }.toSet(),
                enabled = p[7] == "1",
            )
        }.getOrNull()
    }
}
