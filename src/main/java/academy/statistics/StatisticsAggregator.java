package academy.statistics;

import academy.entity.LogEntity;
import academy.entity.statistics.RequestPerDate;
import academy.entity.statistics.ResourceStat;
import academy.entity.statistics.ResponseCode;
import academy.entity.statistics.ResponseSizeInBytes;
import academy.entity.statistics.Statistics;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class StatisticsAggregator {

    private int totalRequestsCount = 0; // общее кол-во запросов, в класс статистику пойдет в исходном виде
    private long totalResponseSize = 0; // общая длина всех ответов, нужна для вычисления среднего значения
    private List<Long> responseSizes =
            new ArrayList<>(); // список всех длин для вычисления максимального значения и перцентиля

    private Map<String, Integer> resourcesCounts =
            new HashMap<>(); // используем map для быстрого поиска значения, будет хранить сам путь к ресурсу и
    // количество его запросов

    private Map<Integer, Integer> statusCodeCounts =
            new HashMap<>(); // используем map для быстрого поиска статус кода, будет хранить статус код и их количество
    // в логе

    private Map<String, Integer> dateCounts =
            new HashMap<>(); // используем map для быстрого посика даты, храним здесь дату в формате yyyy-mm-dd и
    // количество запросов на эту дату, остальное будем вычислять

    private Set<String> uniqueProtocols = new HashSet<>();

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-mm-dd");

    public void processLog(LogEntity log) {

        totalRequestsCount++;
        totalResponseSize += log.getBodyBytesSent();
        responseSizes.add(log.getBodyBytesSent());

        // merge - атомарная операция, можно заменить на put(..., <...>.getOrDefault(...))
        resourcesCounts.merge(log.getPath(), 1, Integer::sum);
        statusCodeCounts.merge(log.getStatus(), 1, Integer::sum);

        String date = log.getZonedDateTime().toLocalDateTime().format(formatter);
        dateCounts.merge(date, 1, Integer::sum);

        uniqueProtocols.add(log.getProtocol());
    }

    public Statistics buildStatistics(List<String> files) {
        Collections.sort(responseSizes);
        ResponseSizeInBytes responseSizeInBytes = getResponseSizeInBytes();
        List<ResourceStat> resourceStats = getResources();
        List<ResponseCode> responseCodes = getResponseCodes();
        List<RequestPerDate> requestsPerDate = getRequestsPerDate();

        Statistics statistics = new Statistics(
                files,
                totalRequestsCount,
                responseSizeInBytes,
                resourceStats,
                responseCodes,
                requestsPerDate,
                new ArrayList<>(uniqueProtocols));
        return statistics;
    }

    private ResponseSizeInBytes getResponseSizeInBytes() {
        double averageResponseSize = Math.round(totalResponseSize / (double) totalRequestsCount * 100.0) / 100.0;
        long maxResponseSize = responseSizes.get(totalRequestsCount - 1);
        double p95 = calculate95Percentile();
        ResponseSizeInBytes responseSizeInBytes = new ResponseSizeInBytes(averageResponseSize, maxResponseSize, p95);
        return responseSizeInBytes;
    }

    private double calculate95Percentile() {
        if (responseSizes.isEmpty()) return 0.0;

        double position = 0.95 * (totalRequestsCount - 1);
        int lowerIndex = (int) Math.floor(position);
        int upperIndex = (int) Math.ceil(position);

        if (upperIndex >= totalRequestsCount) return responseSizes.get(lowerIndex);

        return Math.round((responseSizes.get(lowerIndex) + responseSizes.get(upperIndex)) / 2.0 * 100.0) / 100.0;
    }

    private List<ResourceStat> getResources() {
        List<ResourceStat> resources = new ArrayList<>();
        for (Map.Entry<String, Integer> resource : resourcesCounts.entrySet()) {
            ResourceStat resourceStat = new ResourceStat(resource.getKey(), resource.getValue());
            resources.add(resourceStat);
        }
        return resources;
    }

    private List<ResponseCode> getResponseCodes() {
        List<ResponseCode> responseCodes = new ArrayList<>();
        for (Map.Entry<Integer, Integer> code : statusCodeCounts.entrySet()) {
            ResponseCode responseCode = new ResponseCode(code.getKey(), code.getValue());
            responseCodes.add(responseCode);
        }
        return responseCodes;
    }

    private List<RequestPerDate> getRequestsPerDate() {
        List<RequestPerDate> requestsPerDates = new ArrayList<>();
        for (Map.Entry<String, Integer> dateCount : dateCounts.entrySet()) {
            String date = dateCount.getKey();
            String weekday = getWeekday(date);
            int totalRequestCountDate = dateCount.getValue();
            double percentage =
                    Math.round((totalRequestCountDate / (double) totalRequestsCount * 100.0) * 100.0) / 100.0;
            RequestPerDate requestPerDate = new RequestPerDate(date, weekday, totalRequestCountDate, percentage);
            requestsPerDates.add(requestPerDate);
        }
        return requestsPerDates;
    }

    private String getWeekday(String date) {
        LocalDate date1 = LocalDate.parse(date, formatter);
        return date1.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }
}
