package academy.formatter;

import academy.entity.statistics.RequestPerDate;
import academy.entity.statistics.ResourceStat;
import academy.entity.statistics.ResponseCode;
import academy.entity.statistics.ResponseSizeInBytes;
import academy.entity.statistics.Statistics;
import academy.io.WriteToFile;
import java.util.List;

public class ADOCFormatter implements Formatter {

    private WriteToFile writeToFile;

    @Override
    public void format(Statistics statistics, String file) {
        writeToFile = new WriteToFile();
        String adoc = format(statistics);
        writeToFile.writeToFile(adoc, file);
    }

    private String format(Statistics statistics) {

        ResponseSizeInBytes responseSizeInBytes = statistics.getResponseSizeInBytes();
        List<ResourceStat> resources = statistics.getResources();
        List<ResponseCode> responseCodes = statistics.getResponseCodes();
        List<RequestPerDate> requestPerDates = statistics.getRequestsPerDate();
        List<String> uniqueProtocols = statistics.getUniqueProtocols();

        String adoc = "== Общая информация\n\n";

        adoc +=
            "|===\n" +
                "|Метрика|Значение \n\n";

        String files = String.join(", ", statistics.getFiles());

        adoc +=
            "|Файл(-ы)|" + files + "\n\n";

        int totalRequestsCount = statistics.getTotalRequestsCount();
        adoc +=
            "|Количество запросов|" + totalRequestsCount + "\n\n";

        double avg = responseSizeInBytes.getAverage();
        adoc +=
            "|Средний размер ответа|" + avg + "\n\n";

        double max = responseSizeInBytes.getMax();
        adoc +=
            "|Максимальный размер ответа|" + max + "\n\n";

        double p95 = responseSizeInBytes.getP95();
        adoc +=
            "|95p размера ответа|" + p95 + "\n\n" +
                "|===\n";

        adoc +=
            "\n== Запрашиваемые ресурсы\n\n";

        adoc +=
            "|===\n" +
                "|Ресурс|Количество\n\n";

        for (ResourceStat resource : resources) {
            adoc +=
                "|" + resource.getResource() + "|" + resource.getTotalRequestsCount() + "\n\n";
        }

        adoc +=
            "|===\n";

        adoc +=
            "\n== Коды ответа\n\n";

        adoc +=
            "|===\n" +
            "|Код|Количество\n\n";

        for (ResponseCode responseCode : responseCodes) {
            adoc +=
                "|" + responseCode.getCode() + "|" + responseCode.getTotalResponsesCount() + "\n\n";
        }

        adoc +=
            "|===\n";

        adoc +=
            "\n== Запросы по датам\n\n";

        adoc +=
            "|===\n" +
            "|Дата|День недели|Количество|Процент|\n\n";


        for (RequestPerDate requestPerDate : requestPerDates) {
            adoc +=
                "|" + requestPerDate.getDate() + "|" + requestPerDate.getWeekday() + "|" + requestPerDate.getTotalRequestsCount() + "|" + requestPerDate.getTotalRequestsPercentage() + "%\n\n";
        }

        adoc +=
            "|===\n";

        adoc +=
            "\n== Уникальные протоколы\n\n";

        for (String uniqueProtocol : uniqueProtocols) {
            adoc +=
                " * " + uniqueProtocol + "\n";
        }

        return adoc;
    }


}
