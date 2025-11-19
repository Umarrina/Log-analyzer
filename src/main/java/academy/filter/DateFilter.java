package academy.filter;

import academy.exception.LogAnalyzerException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateFilter {
    private final ZonedDateTime from;
    private final ZonedDateTime to;

    public DateFilter(String from, String to) {
        this.from = parseDateTime(from);
        this.to = parseDateTime(to);

        if (this.from != null && this.to != null && this.from.isAfter(this.to)) {
            throw new LogAnalyzerException("From date cannot be after to date", 2);
        }
    }

    private ZonedDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        try {
            return ZonedDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new LogAnalyzerException("Invalid date format. Use ISO8601 (YYYY-MM-DD)", 2);
        }
    }

    public boolean shouldInclude(ZonedDateTime date) {
        if (from == null && to == null) {
            return true;
        } else if (from != null && to == null) {
            return !date.isBefore(from);
        } else if (from == null && to != null) {
            return !date.isAfter(to);
        } else {
            return !date.isBefore(from) && !date.isAfter(to);
        }
    }
}
