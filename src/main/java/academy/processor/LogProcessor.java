package academy.processor;

import academy.entity.LogEntity;
import academy.entity.source.FileSource;
import academy.exception.LogAnalyzerException;
import academy.filter.DateFilter;
import academy.parser.LogParser;
import academy.statistics.StatisticsAggregator;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogProcessor {
    private static final Logger logger = LogManager.getLogger(LogProcessor.class);

    private final StatisticsAggregator aggregator;
    private final LogParser parser;

    public LogProcessor(StatisticsAggregator aggregator, LogParser parser) {
        this.aggregator = aggregator;
        this.parser = parser;
    }

    public void processSources(List<FileSource> sources, DateFilter dateFilter) {
        for (FileSource source : sources) {
            processSource(source, dateFilter);
        }
    }

    private void processSource(FileSource source, DateFilter dateFilter) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(source.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                processLine(line, dateFilter);
            }
        } catch (Exception e) {
            logger.error("Failed to process source: {}", source.getName(), e);
            throw new LogAnalyzerException("Failed to process file: " + source.getName(), 1);
        }
    }

    private void processLine(String line, DateFilter dateFilter) {
        try {
            LogEntity log = parser.parseStringToLogEntity(line);
            if (log != null && dateFilter.shouldInclude(LocalDate.from(log.getZonedDateTime()))) {
                aggregator.processLog(log);
            }
        } catch (Exception e) {
            logger.warn("Failed to process log line: {}. Error: {}", line, e.getMessage());
        }
    }
}
