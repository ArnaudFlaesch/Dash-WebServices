package com.dash.dashboard.application.service

import com.dash.dashboard.application.port.outbound.IncidentPersistencePort
import com.dash.dashboard.domain.model.incident.Incident
import com.dash.dashboard.domain.model.incident.IncidentStreak
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class IncidentWidgetServiceTest {
    private val today = LocalDate.of(2026, 3, 1)
    private val streakStart = today.minusDays(30)
    private val widgetId = 3

    private val incidentPersistencePort: IncidentPersistencePort = mock()
    private val clock = Clock.fixed(Instant.parse("2026-03-01T08:00:00Z"), ZoneOffset.UTC)
    private val incidentWidgetService = IncidentWidgetService(incidentPersistencePort, clock)

    @Test
    fun shouldRecordEndedStreakAndStartNewOne() {
        whenever(
            incidentPersistencePort.findIncidentByWidgetId(widgetId)
        ).thenReturn(Incident(12, streakStart, widgetId))
        whenever(incidentPersistencePort.saveIncident(any())).thenAnswer { invocation -> invocation.arguments[0] }

        val incident = incidentWidgetService.endStreak(widgetId)

        verify(incidentPersistencePort).saveIncidentStreak(IncidentStreak(0, streakStart, today, 12))
        assertEquals(Incident(12, today, widgetId), incident)
    }

    @Test
    fun shouldCreateIncidentStartingTodayWhenWidgetHasNone() {
        whenever(
            incidentPersistencePort.saveIncident(Incident(0, today, widgetId))
        ).thenReturn(Incident(1, today, widgetId))

        assertEquals(Incident(1, today, widgetId), incidentWidgetService.getIncidentConfigForWidget(widgetId))
    }
}
