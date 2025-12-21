package academy.formatter;

import academy.entity.statistics.RequestPerDate;
import academy.entity.statistics.ResourceStat;
import academy.entity.statistics.ResponseCode;
import academy.entity.statistics.ResponseSizeInBytes;
import academy.entity.statistics.Statistics;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ADOCFormatter implements Formatter {

    private final Logger logger = LogManager.getLogger(ADOCFormatter.class);

    @Override
    public String format(Statistics statistics) {

        ResponseSizeInBytes responseSizeInBytes = statistics.responseSizeInBytes();
        List<ResourceStat> resources = statistics.resources();
        List<ResponseCode> responseCodes = statistics.responseCodes();
        List<RequestPerDate> requestPerDates = statistics.requestsPerDate();
        List<String> uniqueProtocols = statistics.uniqueProtocols();

        String adoc = "== Общая информация\n\n";

        adoc += "|===\n" + "|Метрика|Значение \n\n";

        String files = String.join(", ", statistics.files());

        adoc += "|Файл(-ы)|" + files + "\n\n";

        int totalRequestsCount = statistics.totalRequestsCount();
        adoc += "|Количество запросов|" + totalRequestsCount + "\n\n";

        double avg = responseSizeInBytes.average();
        adoc += "|Средний размер ответа|" + avg + "\n\n";

        double max = responseSizeInBytes.max();
        adoc += "|Максимальный размер ответа|" + max + "\n\n";

        double p95 = responseSizeInBytes.p95();
        adoc += "|95p размера ответа|" + p95 + "\n\n" + "|===\n";

        adoc += "\n== Запрашиваемые ресурсы\n\n";

        adoc += "|===\n" + "|Ресурс|Количество\n\n";

        for (ResourceStat resource : resources) {
            adoc += "|" + resource.resource() + "|" + resource.totalRequestsCount() + "\n\n";
        }

        adoc += "|===\n";

        adoc += "\n== Коды ответа\n\n";

        adoc += "|===\n" + "|Код|Количество\n\n";

        for (ResponseCode responseCode : responseCodes) {
            adoc += "|" + responseCode.code() + "|" + responseCode.totalResponsesCount() + "\n\n";
        }

        adoc += "|===\n";

        adoc += "\n== Запросы по датам\n\n";

        adoc += "|===\n" + "|Дата|День недели|Количество|Процент\n\n";

        for (RequestPerDate requestPerDate : requestPerDates) {
            adoc += "|" + requestPerDate.date() + "|" + requestPerDate.weekday() + "|"
                    + requestPerDate.totalRequestsCount() + "|" + requestPerDate.totalRequestsPercentage()
                    + "%\n\n";
        }

        adoc += "|===\n";

        adoc += "\n== Уникальные протоколы\n\n";

        for (String uniqueProtocol : uniqueProtocols) {
            adoc += " * " + uniqueProtocol + "\n";
        }

        logger.debug("Successfully formatted ADOC");
        return adoc;
    }
}
