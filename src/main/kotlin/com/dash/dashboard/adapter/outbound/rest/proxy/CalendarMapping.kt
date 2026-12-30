package com.dash.dashboard.adapter.outbound.rest.proxy

import com.dash.dashboard.domain.model.calendar.CalendarEvent
import net.fortuna.ical4j.model.Period
import net.fortuna.ical4j.model.Property
import net.fortuna.ical4j.model.TemporalComparator
import net.fortuna.ical4j.model.component.VEvent
import java.time.temporal.Temporal

/** Events without a start or an end date can't be shown on a calendar, so they are mapped to null. */
fun VEvent.toCalendarEvent(): CalendarEvent? =
    getDateTimeStart<Temporal>()?.let { start ->
        getDateTimeEnd<Temporal>()?.let { end ->
            CalendarEvent(start.date, end.date, summary?.value.orEmpty())
        }
    }

/** True for the master event of a recurring series, defined by recurrence rules or dates. */
fun VEvent.isRecurring(): Boolean =
    getRecurrenceId<Temporal>() == null &&
        (getProperties<Property>(Property.RRULE).isNotEmpty() || getProperties<Property>(Property.RDATE).isNotEmpty())

/**
 * Occurrences of a recurring event during the period, as single events.
 * The occurrences replaced by another event of the series (with a RECURRENCE-ID) are left out.
 */
fun VEvent.toOccurrences(
    period: Period<out Temporal>,
    replacedStarts: List<Temporal>
): List<CalendarEvent> {
    // Same condition as for single events: an event without end date is not shown
    // (without start date, there is no occurrence)
    if (getDateTimeEnd<Temporal>() == null) {
        return emptyList()
    }
    val description = summary?.value.orEmpty()
    return calculateRecurrenceSet<Temporal>(period)
        .filterNot { occurrence ->
            replacedStarts.any { TemporalComparator.INSTANCE.compare(it, occurrence.start) == 0 }
        }.map { occurrence -> CalendarEvent(occurrence.start, occurrence.end, description) }
}
