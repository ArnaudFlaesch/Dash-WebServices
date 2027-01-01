package com.dash.dashboard.domain.model.incident

import java.time.LocalDate

/** The incident tracker of a widget: the current streak without incident started at [lastIncidentDate]. */
data class Incident(
    val id: Int,
    val lastIncidentDate: LocalDate,
    val widgetId: Int
) {
    /** The tracker with a streak starting at [date]. */
    fun restartedAt(date: LocalDate): Incident = copy(lastIncidentDate = date)

    /** Ends the current streak at [date]: the streak to record, and the tracker with a new streak starting then. */
    fun endStreakAt(date: LocalDate): Pair<IncidentStreak, Incident> =
        IncidentStreak.new(streakStartDate = lastIncidentDate, streakEndDate = date, incidentId = id) to
            restartedAt(date)

    companion object {
        /** A tracker not saved yet, its first streak starting at [date]. */
        fun newStartingAt(
            date: LocalDate,
            widgetId: Int
        ): Incident = Incident(id = 0, lastIncidentDate = date, widgetId = widgetId)
    }
}
