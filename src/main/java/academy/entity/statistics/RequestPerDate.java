package academy.entity.statistics;

import java.io.Serializable;

public class RequestPerDate implements Serializable {
    private String date;
    private String weekday;
    private int totalRequestsCount;
    private double totalRequestsPercentage;

    public RequestPerDate(String date, String weekday, int totalRequestCount, double totalRequestPercentage) {
        this.date = date;
        this.weekday = weekday;
        this.totalRequestsCount = totalRequestCount;
        this.totalRequestsPercentage = totalRequestPercentage;
    }

    public String getDate() {
        return date;
    }

    public String getWeekday() {
        return weekday;
    }

    public int getTotalRequestsCount() {
        return totalRequestsCount;
    }

    public double getTotalRequestsPercentage() {
        return totalRequestsPercentage;
    }
}
