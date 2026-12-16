package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class MessageTimeTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    @Test
    public void todayShowsOnlyTheTime() {
        assertEquals("18:42", MessageTime.format(LocalDateTime.of(2026, 12, 8, 18, 42), TODAY));
        assertEquals("00:05", MessageTime.format(LocalDateTime.of(2026, 12, 8, 0, 5), TODAY));
    }

    @Test
    public void yesterdayIsWrittenOut() {
        assertEquals("Yesterday, 10:43", MessageTime.format(LocalDateTime.of(2026, 12, 7, 10, 43), TODAY));
        assertEquals("Yesterday, 23:59", MessageTime.format(LocalDateTime.of(2026, 12, 7, 23, 59), TODAY));
    }

    @Test
    public void twoDaysAgoShowsTheDate() {
        assertEquals("6/12/26, 18:42", MessageTime.format(LocalDateTime.of(2026, 12, 6, 18, 42), TODAY));
    }

    @Test
    public void yesterdayCanBeInAnotherMonthOrYear() {
        LocalDate newYearsDay = LocalDate.of(2027, 1, 1);

        assertEquals("Yesterday, 22:00", MessageTime.format(LocalDateTime.of(2026, 12, 31, 22, 0), newYearsDay));
        assertEquals("30/12/26, 22:00", MessageTime.format(LocalDateTime.of(2026, 12, 30, 22, 0), newYearsDay));
    }

    @Test
    public void olderMessagesShowTheirYear() {
        assertEquals("15/3/25, 09:30", MessageTime.format(LocalDateTime.of(2025, 3, 15, 9, 30), TODAY));
    }
}
