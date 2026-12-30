package com.dash.dashboard.adapter.outbound.rest.proxy

import com.dash.dashboard.domain.model.calendar.CalendarEvent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.core.ParameterizedTypeReference
import java.time.*

class IcalCalendarAdapterTests {
    private val proxyClient: ProxyClient = mock()
    private val clock = Clock.fixed(Instant.parse("2026-12-30T10:00:00Z"), ZoneId.of("Europe/Paris"))
    private val icalCalendarAdapter = IcalCalendarAdapter(proxyClient, clock)

    private fun mockCalendar(vararg events: String) {
        val calendar =
            listOf("BEGIN:VCALENDAR", "PRODID:-//Test//Test//EN", "VERSION:2.0", *events, "END:VCALENDAR")
                .joinToString("\r\n") { it.trimIndent().replace("\n", "\r\n") }
        whenever(proxyClient.get(any(), any<ParameterizedTypeReference<String>>())).thenReturn(calendar)
    }

    @Test
    fun shouldDefaultMissingSummaryAndSkipEventsWithoutDates() {
        mockCalendar(
            """
            BEGIN:VEVENT
            DTSTART;VALUE=DATE:20221101
            DTEND;VALUE=DATE:20221102
            DTSTAMP:20220319T185542Z
            UID:no-summary@test
            END:VEVENT
            """,
            """
            BEGIN:VEVENT
            DTSTART;VALUE=DATE:20221225
            DTSTAMP:20220319T185542Z
            UID:no-end@test
            SUMMARY:No end date
            END:VEVENT
            """,
            """
            BEGIN:VEVENT
            DTSTAMP:20220319T185542Z
            UID:no-start@test
            SUMMARY:No start date
            END:VEVENT
            """
        )

        val events = icalCalendarAdapter.getCalendarEvents("https://calendar.test/basic.ics")

        assertEquals(
            listOf(CalendarEvent(LocalDate.of(2022, 11, 1), LocalDate.of(2022, 11, 2), "")),
            events
        )
    }

    @Test
    fun shouldExpandYearlyEventsFromOneYearBeforeToTwoYearsAfterToday() {
        mockCalendar(
            """
            BEGIN:VEVENT
            DTSTART;VALUE=DATE:19900315
            DTEND;VALUE=DATE:19900316
            RRULE:FREQ=YEARLY
            DTSTAMP:20220319T185542Z
            UID:birthday@test
            SUMMARY:Anniversaire
            END:VEVENT
            """
        )

        val events = icalCalendarAdapter.getCalendarEvents("https://calendar.test/birthdays.ics")

        assertEquals(
            listOf(2026, 2027, 2028).map { year ->
                CalendarEvent(LocalDate.of(year, 3, 15), LocalDate.of(year, 3, 16), "Anniversaire")
            },
            events.sortedBy { it.startDate as LocalDate }
        )
    }

    @Test
    fun shouldExpandRecurrenceDatesAndSkipRecurringEventsWithoutDates() {
        mockCalendar(
            """
            BEGIN:VEVENT
            DTSTART;VALUE=DATE:20260601
            DTEND;VALUE=DATE:20260602
            RDATE;VALUE=DATE:20260901
            DTSTAMP:20220319T185542Z
            END:VEVENT
            """,
            """
            BEGIN:VEVENT
            DTSTART;VALUE=DATE:20260101
            RRULE:FREQ=MONTHLY
            DTSTAMP:20220319T185542Z
            UID:no-end@test
            SUMMARY:No end date
            END:VEVENT
            """,
            """
            BEGIN:VEVENT
            DTEND;VALUE=DATE:20260102
            RRULE:FREQ=MONTHLY
            DTSTAMP:20220319T185542Z
            UID:no-start@test
            SUMMARY:No start date
            END:VEVENT
            """
        )

        val events = icalCalendarAdapter.getCalendarEvents("https://calendar.test/rdate.ics")

        assertEquals(
            listOf(
                CalendarEvent(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 2), ""),
                CalendarEvent(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 2), "")
            ),
            events.sortedBy { it.startDate as LocalDate }
        )
    }

    @Test
    fun shouldSkipExcludedAndReplacedOccurrencesOfRecurringEvents() {
        val paris = ZoneId.of("Europe/Paris")
        mockCalendar(
            """
            BEGIN:VEVENT
            DTSTART;TZID=Europe/Paris:20261207T090000
            DTEND;TZID=Europe/Paris:20261207T100000
            RRULE:FREQ=WEEKLY;COUNT=4
            EXDATE;TZID=Europe/Paris:20261214T090000
            DTSTAMP:20220319T185542Z
            UID:meeting@test
            SUMMARY:Réunion
            END:VEVENT
            """,
            """
            BEGIN:VEVENT
            RECURRENCE-ID;TZID=Europe/Paris:20261221T090000
            DTSTART;TZID=Europe/Paris:20261222T140000
            DTEND;TZID=Europe/Paris:20261222T150000
            DTSTAMP:20220319T185542Z
            UID:meeting@test
            SUMMARY:Réunion déplacée
            END:VEVENT
            """
        )

        val events = icalCalendarAdapter.getCalendarEvents("https://calendar.test/meetings.ics")

        // ical4j gives its own ids to the time zones of the calendar: the instants are compared
        fun occurrence(
            day: Int,
            hour: Int,
            description: String
        ) = Triple(
            ZonedDateTime.of(2026, 12, day, hour, 0, 0, 0, paris).toInstant(),
            ZonedDateTime.of(2026, 12, day, hour + 1, 0, 0, 0, paris).toInstant(),
            description
        )
        assertEquals(
            listOf(occurrence(7, 9, "Réunion"), occurrence(22, 14, "Réunion déplacée"), occurrence(28, 9, "Réunion")),
            events
                .map { Triple(Instant.from(it.startDate), Instant.from(it.endDate), it.description) }
                .sortedBy { it.first }
        )
    }
}
