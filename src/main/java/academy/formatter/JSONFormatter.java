package academy.formatter;

import academy.entity.statistics.Statistics;
import academy.io.WriteToFile;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

public class JSONFormatter implements Formatter {

    private final ObjectMapper mapper = new ObjectMapper();
    private final WriteToFile writeToFile = new WriteToFile();

    public JSONFormatter() {
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        DefaultPrettyPrinter printer = new DefaultPrettyPrinter();
        printer.indentArraysWith(DefaultIndenter.SYSTEM_LINEFEED_INSTANCE);
        mapper.setDefaultPrettyPrinter(printer);
    }

    @Override
    public void format(Statistics statistics, String file) {
        try {
            String json = mapper.writeValueAsString(statistics);
            writeToFile.writeToFile(json, file);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
