package academy.statistics;

import academy.entity.LogEntity;
import academy.entity.statistics.RequestPerDate;
import academy.entity.statistics.ResourceStat;
import academy.entity.statistics.ResponseCode;
import academy.entity.statistics.ResponseSizeInBytes;
import academy.entity.statistics.Statistics;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class StatisticsAggregator {

    private static final Logger logger = LogManager.getLogger(StatisticsAggregator.class);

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

    private Set<String> uniqueProtocols = new LinkedHashSet<>();

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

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
        logger.info("Building statistics from {} processed logs", totalRequestsCount);

        Collections.sort(responseSizes);
        ResponseSizeInBytes responseSizeInBytes = getResponseSizeInBytes();
        List<ResourceStat> resourceStats = getResources();
        List<ResponseCode> responseCodes = getResponseCodes();
        List<RequestPerDate> requestsPerDate = getRequestsPerDate();
        List<String> sortedProtocols = getSortedProtocols();

        Statistics statistics = new Statistics(
                files,
                totalRequestsCount,
                responseSizeInBytes,
                resourceStats,
                responseCodes,
                requestsPerDate,
                sortedProtocols);

        logger.debug("Statistics built: totalRequests={}, uniqueResources={}", totalRequestsCount, resourcesCounts.size());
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
        double index = 0.95 * (responseSizes.size() - 1);
        int lowerIndex = (int) Math.floor(index);

        if (lowerIndex >= responseSizes.size() - 1) {
            return responseSizes.get(responseSizes.size() - 1);
        }

        double fraction = index - lowerIndex;
        double result = responseSizes.get(lowerIndex)
                + fraction * (responseSizes.get(lowerIndex + 1) - responseSizes.get(lowerIndex));

        return Math.round(result * 100.0) / 100.0;
    }

    private List<ResourceStat> getResources() {
        List<ResourceStat> resources = new ArrayList<>();
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(resourcesCounts.entrySet());

        Collections.sort(entries, (e1, e2) -> e2.getValue() - e1.getValue());

        int limit = Math.min(10, entries.size());
        for (int i = 0; i < limit; i++) {
            Map.Entry<String, Integer> entry = entries.get(i);
            resources.add(new ResourceStat(entry.getKey(), entry.getValue()));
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

    private List<String> getSortedProtocols() {
        List<String> protocols = new ArrayList<>(uniqueProtocols);

        protocols.sort((a, b) -> {
            Map<String, Integer> priority = new HashMap<>();
            priority.put("HTTP/1.1", 1);
            priority.put("HTTP/1.0", 2);
            priority.put("HTTP/2.1", 3);
            priority.put("grpc", 4);

            return Integer.compare(priority.getOrDefault(a, 5), priority.getOrDefault(b, 5));
        });

        return protocols;
    }
}
