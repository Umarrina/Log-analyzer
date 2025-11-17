package academy.formatter;

import academy.entity.statistics.RequestPerDate;
import academy.entity.statistics.ResourceStat;
import academy.entity.statistics.ResponseCode;
import academy.entity.statistics.ResponseSizeInBytes;
import academy.entity.statistics.Statistics;
import academy.io.WriteToFile;
import java.util.List;

public class MarkdownFormatter implements Formatter {

    private WriteToFile writeToFile;

    @Override
    public void format(Statistics statistics, String file) {
        writeToFile = new WriteToFile();
        String markdown = format(statistics);
        writeToFile.writeToFile(markdown, file);
    }

    public String format(Statistics statistics) {

        ResponseSizeInBytes responseSizeInBytes = statistics.getResponseSizeInBytes();
        List<ResourceStat> resources = statistics.getResources();
        List<ResponseCode> responseCodes = statistics.getResponseCodes();
        List<RequestPerDate> requestPerDates = statistics.getRequestsPerDate();
        List<String> uniqueProtocols =  statistics.getUniqueProtocols();

        String markdown = "### Общая информация\n\n";

        markdown +=
            "|Метрика|Значение|\n" +
            "|---|---|\n";

        String files = String.join(", ", statistics.getFiles());
        markdown += "|Файл(-ы)|" + files + "|\n";

        int totalRequestsCount = statistics.getTotalRequestsCount();
        markdown +=
            "|Количество запросов|" + totalRequestsCount + "|\n";

        double avg = responseSizeInBytes.getAverage();
        markdown +=
            "|Средний размер ответа|" + avg + "|\n";

        double max = responseSizeInBytes.getMax();
        markdown +=
            "|Максимальный размер ответа|" + max + "|\n";

        double p95 = responseSizeInBytes.getP95();
        markdown +=
            "|95p размера ответа|" + p95 + "|\n";

        markdown +=
            "\n### Запрашиваемые ресурсы\n\n";

        markdown +=
                "|Ресурс|Количество|\n" +
                "|---|---|\n";

        for (ResourceStat resource : resources) {
            markdown +=
                "|" + resource.getResource() + "|" + resource.getTotalRequestsCount() + "|\n";
        }

        markdown +=
            "\n### Коды ответа\n\n";

        markdown +=
                "|Код|Количество|\n" +
                "|---|---|\n";

        for (ResponseCode responseCode : responseCodes) {
            markdown +=
                "|" + responseCode.getCode() + "|" + responseCode.getTotalResponsesCount() + "|\n";
        }

        markdown +=
            "\n### Запросы по датам\n\n";

        markdown +=
                "|Дата|День недели|Количество|Процент|\n" +
                "|---|---|---|---|\n";

        for (RequestPerDate requestPerDate : requestPerDates) {
            markdown +=
                "|" + requestPerDate.getDate() + "|" + requestPerDate.getWeekday() + "|" + requestPerDate.getTotalRequestsCount() + "|" + requestPerDate.getTotalRequestsPercentage() + "%|\n";
        }

        markdown +=
            "\n### Уникальные протоколы\n\n";

        for (String uniqueProtocol : uniqueProtocols) {
            markdown +=
                " - " + uniqueProtocol + "\n";
        }

        return markdown;
    }

}
