package academy.io;

import academy.entity.LogEntity;
import academy.entity.statistics.Statistics;
import academy.exception.LogAnalyzerException;
import academy.parser.LogParser;
import academy.statistics.StatisticsAggregator;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ReadFromFile {

    private static final Logger logger = LogManager.getLogger(ReadFromFile.class);

    private StatisticsAggregator statisticsAggregator;
    private LogParser logParser = new LogParser();
    private Statistics statistics;
    private ZonedDateTime from;
    private ZonedDateTime to;

    public Statistics readSources(String path, String from, String to) {
        logger.info("Starting to process files from path: {}", path);

        statisticsAggregator = new StatisticsAggregator();

        try {
            if (from != null && !from.trim().isEmpty()) {
                this.from = ZonedDateTime.parse(from, DateTimeFormatter.ISO_DATE_TIME);
                ;
            }
            if (to != null && !to.trim().isEmpty()) {
                this.to = ZonedDateTime.parse(to, DateTimeFormatter.ISO_DATE_TIME);
            }
        } catch (DateTimeParseException e) {
            throw new LogAnalyzerException("Invalid date format. Use ISO8601 (YYYY-MM-DD)", 2);
        }

        if (this.from != null && this.to != null && this.from.isAfter(this.to)) {
            throw new LogAnalyzerException("From date cannot be after to date", 2); // ← LogAnalyzerException
        }

        List<String> files = new ArrayList<>();

        if (path.startsWith("http://") || path.startsWith("https://")) {
            readRemoteFiles(path);
            files.add(path);
        } else if (path.contains("*")) {
            List<File> fileList = expandGlob(path);
            for (File file : fileList) {
                readLocaleFiles(file.getAbsolutePath());
                files.add(file.getName());
            }
        } else if (path.endsWith(".txt") || path.endsWith(".log")) {
            readLocaleFiles(path);
            files.add(new File(path).getName());
        } else {
            throw new LogAnalyzerException("Unsupported file format: " + path, 2);
        }

        statistics = statisticsAggregator.buildStatistics(files);
        logger.info("Successfully processed all files");
        return statistics;
    }

    private void readLocaleFiles(String filePath) {
        logger.info("Reading local file: {}", filePath);
        File file = new File(filePath);
        if (!file.exists()) {
            throw new LogAnalyzerException("File not found: " + filePath, 2);
        }
        try {
            processSource(new FileReader(file));
            logger.debug("Successfully processed local file: {}", filePath);
        } catch (FileNotFoundException e) {
            throw new LogAnalyzerException("File not found: " + filePath, 2);
        }
    }

    private void readRemoteFiles(String siteUrl) {
        logger.info("Reading remote file: {}", siteUrl);
        HttpURLConnection connection = null;
        try {
            URL url = new URL(siteUrl);
            connection = (HttpURLConnection) url.openConnection();
            int code = connection.getResponseCode();

            if (code == 200) {
                logger.debug("Successfully connected to remote file: {}", siteUrl);
                processSource(new InputStreamReader(connection.getInputStream()));
            } else if (code == 404) {
                throw new LogAnalyzerException("Remote file not found (404): " + siteUrl, 2);
            } else {
                throw new LogAnalyzerException("HTTP error " + code + " for URL: " + siteUrl, 1);
            }
        } catch (MalformedURLException e) {
            throw new LogAnalyzerException("Invalid URL: " + siteUrl, 2);
        } catch (IOException e) {
            throw new LogAnalyzerException("Failed to read remote file: " + siteUrl, 1);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private List<File> expandGlob(String pattern) {
        logger.debug("Expanding glob pattern: {}", pattern);

        int lastSeparator = Math.max(pattern.lastIndexOf(File.separatorChar), pattern.lastIndexOf('/'));

        if (lastSeparator == -1) {
            throw new LogAnalyzerException("Invalid glob pattern: " + pattern, 2);
        }

        String dirPath = pattern.substring(0, lastSeparator);
        String filePattern = pattern.substring(lastSeparator + 1);

        File directory = new File(dirPath);
        if (!directory.exists() || !directory.isDirectory()) {
            throw new LogAnalyzerException("Directory not found: " + dirPath, 2);
        }

        String regex = filePattern.replace(".", "\\.").replace("*", ".*").replace("?", ".");
        logger.debug("Converted glob pattern to regex: {}", regex);

        File[] allFiles = directory.listFiles();
        List<File> files = new ArrayList<>();

        if (allFiles != null) {
            for (File file : allFiles) {
                if (file.isFile() && file.getName().matches(regex)) {
                    if (file.getName().endsWith(".txt") || file.getName().endsWith(".log")) {
                        logger.debug("Found matching file: {}", file.getName());
                        files.add(file);
                    } else {
                        logger.debug("Skipping file with unsupported extension: {}", file.getName());
                    }
                }
            }
        }

        if (files.isEmpty()) {
            throw new LogAnalyzerException("No files found matching pattern: " + pattern, 2);
        }

        logger.info("Found {} files matching pattern: {}", files.size(), pattern);
        return files;
    }

    private void processSource(Reader reader) {
        try (BufferedReader bf = new BufferedReader(reader)) {
            String line;
            while ((line = bf.readLine()) != null) {
                try {
                    LogEntity log = logParser.parseStringToLogEntity(line);
                    if (log != null && checkDateLog(log.getZonedDateTime())) {
                        statisticsAggregator.processLog(log);
                    }
                } catch (Exception e) {
                    logger.warn("Failed to process log line: {}. Error: {}", line, e.getMessage());
                }
            }
            logger.debug("Finished processing source");
        } catch (IOException e) {
            throw new LogAnalyzerException("Failed to read source: " + e.getMessage(), 1);
        }
    }

    private boolean checkDateLog(ZonedDateTime logDateTime) {
        boolean result;
        if (from == null && to == null) {
            result = true;
        } else if (from != null && to == null) {
            result = !logDateTime.isBefore(from);
        } else if (from == null && to != null) {
            result = !logDateTime.isAfter(to);
        } else {
            result = !logDateTime.isBefore(from) && !logDateTime.isAfter(to);
        }
        logger.debug("Date check for {}: from={}, to={}, result={}", logDateTime, from, to, result);
        return result;
    }
}
