package academy.filter;

import academy.exception.LogAnalyzerException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateFilter {
    private final LocalDate from;
    private final LocalDate to;

    public DateFilter(LocalDate from, LocalDate to) {
        this.from = from;
        this.to = to;
    }

    public static DateFilter create(String from, String to) {
        validateDates(from, to);
        LocalDate fromDate = parseDate(from);
        LocalDate toDate = parseDate(to);
        return new DateFilter(fromDate, toDate);
    }

    private static void validateDates(String from, String to) {
        if (from != null && from.trim().isEmpty()) {
            throw new LogAnalyzerException("from date cannot be empty", 2);
        }
        if (to != null && to.trim().isEmpty()) {
            throw new LogAnalyzerException("to date cannot be empty", 2);
        }

        if (from != null && to != null) {
            try {
                LocalDate fromDate = LocalDate.parse(from.trim());
                LocalDate toDate = LocalDate.parse(to.trim());
                if (fromDate.isAfter(toDate)) {
                    throw new LogAnalyzerException("From date cannot be after to date", 2);
                }
            } catch (DateTimeParseException e) {
                throw new LogAnalyzerException("Invalid date format. Use ISO8601 format (YYYY-MM-DD)", 2);
            }
        }
    }

    private static LocalDate parseDate(String dateStr) {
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
