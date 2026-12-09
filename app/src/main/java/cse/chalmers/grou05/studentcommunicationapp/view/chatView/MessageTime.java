package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * How a message's time is shown: only the time for today's messages, e.g. "18:42",
 * "Yesterday, 18:42" for yesterday's, and the date for older ones, e.g. "6/12/26, 18:42".
 */
final class MessageTime {
    private static final DateTimeFormatter TODAY_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter EARLIER_FORMAT = DateTimeFormatter.ofPattern("d/M/yy, HH:mm");

    private MessageTime() {}

    // today is passed in instead of read here, so the rule can be tested with any date.
    // Only the time, e.g. "18:42". Shown next to a message that continues a group on hover:
    // the first message of the group already shows the day.
    static String timeOnly(LocalDateTime time) {
        return time.format(TODAY_FORMAT);
    }

    static String format(LocalDateTime time, LocalDate today) {
        LocalDate day = time.toLocalDate();
        if (day.equals(today.minusDays(1))) {
            return "Yesterday, " + time.format(TODAY_FORMAT);
        }
        return time.format(day.isBefore(today) ? EARLIER_FORMAT : TODAY_FORMAT);
    }
}
