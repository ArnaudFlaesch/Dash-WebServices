package com.dash.dashboard.domain.model.incident

import java.time.LocalDate

data class IncidentStreak(
    val id: Int,
    val streakStartDate: LocalDate,
    val streakEndDate: LocalDate,
    val incidentId: Int
) {
    companion object {
        /** A streak not saved yet. */
        fun new(
            streakStartDate: LocalDate,
            streakEndDate: LocalDate,
            incidentId: Int
        ): IncidentStreak = IncidentStreak(0, streakStartDate, streakEndDate, incidentId)
    }
}
