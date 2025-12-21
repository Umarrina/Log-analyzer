package academy.formatter;

import academy.entity.statistics.RequestPerDate;
import academy.entity.statistics.ResourceStat;
import academy.entity.statistics.ResponseCode;
import academy.entity.statistics.ResponseSizeInBytes;
import academy.entity.statistics.Statistics;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MarkdownFormatter implements Formatter {

    private final Logger logger = LogManager.getLogger(MarkdownFormatter.class);

    @Override
    public String format(Statistics statistics) {

        ResponseSizeInBytes responseSizeInBytes = statistics.responseSizeInBytes();
        List<ResourceStat> resources = statistics.resources();
        List<ResponseCode> responseCodes = statistics.responseCodes();
        List<RequestPerDate> requestPerDates = statistics.requestsPerDate();
        List<String> uniqueProtocols = statistics.uniqueProtocols();

        String markdown = "### Общая информация\n\n";

        markdown += "|Метрика|Значение|\n" + "|:---:|---:|\n";

        String files = String.join(", ", statistics.files());
        markdown += "|Файл(-ы)|" + files + "|\n";

        int totalRequestsCount = statistics.totalRequestsCount();
        markdown += "|Количество запросов|" + totalRequestsCount + "|\n";

        double avg = responseSizeInBytes.average();
        markdown += "|Средний размер ответа|" + avg + "|\n";

        double max = responseSizeInBytes.max();
        markdown += "|Максимальный размер ответа|" + max + "|\n";

        double p95 = responseSizeInBytes.p95();
        markdown += "|95p размера ответа|" + p95 + "|\n";

        markdown += "\n### Запрашиваемые ресурсы\n\n";

        markdown += "|Ресурс|Количество|\n" + "|:---:|---:|\n";

        for (ResourceStat resource : resources) {
            markdown += "|" + resource.resource() + "|" + resource.totalRequestsCount() + "|\n";
        }

        markdown += "\n### Коды ответа\n\n";

        markdown += "|Код|Количество|\n" + "|:---:|---:|\n";

        for (ResponseCode responseCode : responseCodes) {
            markdown += "|" + responseCode.code() + "|" + responseCode.totalResponsesCount() + "|\n";
        }

        markdown += "\n### Запросы по датам\n\n";

        markdown += "|Дата|День недели|Количество|Процент|\n" + "|:---:|---:|---:|---:|\n";

        for (RequestPerDate requestPerDate : requestPerDates) {
            markdown += "|" + requestPerDate.date() + "|" + requestPerDate.weekday() + "|"
                    + requestPerDate.totalRequestsCount() + "|" + requestPerDate.totalRequestsPercentage()
                    + "%|\n";
        }

        markdown += "\n### Уникальные протоколы\n\n";

        for (String uniqueProtocol : uniqueProtocols) {
            markdown += " - " + uniqueProtocol + "\n";
        }

        logger.debug("Successfully formatted Markdown");
        return markdown;
    }
}
