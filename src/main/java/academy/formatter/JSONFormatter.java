package academy.formatter;

import academy.entity.statistics.Statistics;
import academy.exception.LogAnalyzerException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JSONFormatter implements Formatter {

    private final Logger logger = LogManager.getLogger(JSONFormatter.class);
    private final ObjectMapper mapper = new ObjectMapper();

    public JSONFormatter() {
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        DefaultPrettyPrinter printer = new DefaultPrettyPrinter();
        printer.indentArraysWith(DefaultIndenter.SYSTEM_LINEFEED_INSTANCE);
        mapper.setDefaultPrettyPrinter(printer);
    }

    @Override
    public String format(Statistics statistics) {
        String json = "";
        try {
            json = mapper.writeValueAsString(statistics);
            logger.debug("Successfully formatted JSON");
        } catch (JsonProcessingException e) {
            logger.error("JSON processing error: {}", e.getMessage());
            throw new LogAnalyzerException("Failed to format JSON: " + e.getMessage(), 1);
        } catch (IllegalArgumentException e) {
            logger.error("Output file error: {}", e.getMessage());
            throw new LogAnalyzerException(e.getMessage(), 2);
        } catch (Exception e) {
            logger.error("Unexpected error in JSON formatter: {}", e.getMessage());
            throw new LogAnalyzerException("Unexpected formatting error: " + e.getMessage(), 1);
        }
        return json;
    }
}
