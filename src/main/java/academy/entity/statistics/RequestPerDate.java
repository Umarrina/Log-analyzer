package academy.entity.statistics;

import java.io.Serializable;

public record RequestPerDate(String date, String weekday, int totalRequestsCount, double totalRequestsPercentage)
        implements Serializable {}
