package academy.filter;

import academy.exception.LogAnalyzerException;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateFilter {
    private final LocalDate from;
    private final LocalDate to;

    public DateFilter(String from, String to) {
        this.from = parseDate(from);
        this.to = parseDate(to);

        if (this.from != null && this.to != null && this.from.isAfter(this.to)) {
            throw new LogAnalyzerException("From date cannot be after to date", 2);
        }
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr.trim(), DateTimeFormatter.ISO_DATE);
        } catch (DateTimeParseException e) {
            throw new LogAnalyzerException("Invalid date format. Use ISO8601 (YYYY-MM-DD)", 2);
        }
    }


    public boolean shouldInclude(LocalDate date) {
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
