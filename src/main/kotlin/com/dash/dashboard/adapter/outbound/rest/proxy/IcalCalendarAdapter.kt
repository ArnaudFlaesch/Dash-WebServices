package com.dash.dashboard.adapter.outbound.rest.proxy

import com.dash.dashboard.application.port.outbound.CalendarPort
import com.dash.dashboard.domain.model.calendar.CalendarEvent
import net.fortuna.ical4j.data.CalendarBuilder
import net.fortuna.ical4j.model.Component
import net.fortuna.ical4j.model.Period
import net.fortuna.ical4j.model.component.VEvent
import net.fortuna.ical4j.model.property.Uid
import java.io.StringReader
import java.net.URI
import java.time.Clock
import java.time.LocalDate
import java.time.temporal.Temporal

/** Reads the events of iCal calendars. */
@org.springframework.stereotype.Component
class IcalCalendarAdapter(
    private val proxyClient: ProxyClient,
    private val clock: Clock
) : CalendarPort {
    override fun getCalendarEvents(calendarUrl: String): List<CalendarEvent> {
        val events =
            proxyClient
                .get(URI.create(calendarUrl), typeReference<String>())
                .let { CalendarBuilder().build(StringReader(it)) }
                .getComponents<VEvent>(Component.VEVENT)
        val replacedStartsByUid = events.replacedOccurrenceStartsByUid()
        val recurrencePeriod = recurrencePeriod()
        return events.flatMap { event ->
            if (event.isRecurring()) {
                event.toOccurrences(recurrencePeriod, replacedStartsByUid[event.uidValue].orEmpty())
            } else {
                listOfNotNull(event.toCalendarEvent())
            }
        }
    }

    /** Recurring events can be endless: their occurrences are only computed around today. */
    private fun recurrencePeriod(): Period<Temporal> {
        val today = LocalDate.now(clock)
        val start = today.minusYears(RECURRENCE_YEARS_BEFORE).atStartOfDay(clock.zone)
        val end = today.plusYears(RECURRENCE_YEARS_AFTER).atStartOfDay(clock.zone)
        return Period(start, end)
    }

    /** Starts of the occurrences replaced by a modified event (with a RECURRENCE-ID), by series. */
    private fun List<VEvent>.replacedOccurrenceStartsByUid(): Map<String?, List<Temporal>> =
        mapNotNull { event -> event.getRecurrenceId<Temporal>()?.let { event.uidValue to it.date } }
            .groupBy({ it.first }, { it.second })

    // UID is mandatory, but a calendar might still lack it
    private val VEvent.uidValue: String?
        get() = uid.map(Uid::getValue).orElse(null)

    private companion object {
        const val RECURRENCE_YEARS_BEFORE = 1L
        const val RECURRENCE_YEARS_AFTER = 2L
    }
}
