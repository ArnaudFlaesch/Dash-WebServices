package com.dash.dashboard.adapter.outbound.persistence.widget

import com.dash.dashboard.adapter.outbound.persistence.incident.IncidentRepository
import com.dash.dashboard.adapter.outbound.persistence.incident.IncidentStreakRepository
import org.springframework.stereotype.Component

/** Deletes the rows referencing widgets (incident widget data), which would otherwise block their deletion. */
@Component
class WidgetLinkedDataCleaner(
    private val incidentRepository: IncidentRepository,
    private val incidentStreakRepository: IncidentStreakRepository
) {
    fun deleteWidgetsData(widgetIds: Collection<Int>) =
        widgetIds
            .takeIf(Collection<Int>::isNotEmpty)
            ?.also(incidentStreakRepository::deleteByWidgetIds)
            ?.let(incidentRepository::deleteByWidgetIds)
}
