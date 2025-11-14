package academy.entity.statistics;

public class RequestPerDate {
    private String date;
    private String weekday;
    private int totalRequestCount;
    private double totalRequestPercentage;

    public RequestPerDate(String date, String weekday, int totalRequestCount, double totalRequestPercentage) {
        this.date = date;
        this.weekday = weekday;
        this.totalRequestCount = totalRequestCount;
        this.totalRequestPercentage = totalRequestPercentage;
    }
}
