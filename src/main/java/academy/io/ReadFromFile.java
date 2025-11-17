package academy.io;

import academy.entity.LogEntity;
import academy.entity.statistics.Statistics;
import academy.parser.LogParser;
import academy.statistics.StatisticsAggregator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReadFromFile {

    private static final Logger logger = LogManager.getLogger(ReadFromFile.class);

    private StatisticsAggregator statisticsAggregator;
    private LogParser logParser = new LogParser();
    private Statistics statistics;
    private ZonedDateTime from;
    private ZonedDateTime to;

    public Statistics readSources(List<String> files, String from, String to) {
        logger.info("Starting to process {} files", files.size());

        statisticsAggregator = new StatisticsAggregator();

        if (from != null && !from.trim().isEmpty()) {
            this.from = LocalDate.parse(from).atStartOfDay(ZoneOffset.UTC);
        }
        if (to != null && !to.trim().isEmpty()) {
            this.to = LocalDate.parse(to).atTime(23, 59, 59).atZone(ZoneOffset.UTC);
        }

        if (this.from != null && this.to != null && this.from.isAfter(this.to)) {
            logger.error("Invalid date range: from {} is after to {}", this.from, this.to);
            throw new IllegalArgumentException("From date cannot be after to date");
        }

        for (String file : files) {
            logger.debug("Processing file: {}", file);
            if (file.startsWith("http://") || file.startsWith("https://")) {
                readRemoteFiles(file);
            } else if (file.contains("*") || file.contains("?") || file.contains("[")) {
                List<File> fileList = expandGlob(file);
                for (File file1 : fileList) {
                    readLocaleFiles(file1.getAbsolutePath());
                }
            } else if (file.endsWith(".txt") || file.endsWith(".log")) {
                readLocaleFiles(file);
            } else {
                logger.error("Unsupported file format: {}", file);
                throw new IllegalArgumentException("Invalid source: " + file);
            }
        }
        statistics = statisticsAggregator.buildStatistics(files);
        logger.info("Successfully processed all files");
        return statistics;
    }

    private void readLocaleFiles(String filePath) {
        logger.info("Reading local file: {}", filePath);
        File file = new File(filePath);
        if (!file.exists()) {
            logger.error("Local file not found: {}", filePath);
            throw new IllegalArgumentException("File not found: " + filePath);
        }
        try {
            processSource(new FileReader(file));
            logger.debug("Successfully processed local file: {}", filePath);
        } catch (FileNotFoundException e) {
            logger.error("Local file not found: {}", filePath);
            throw new IllegalArgumentException("File not found: " + filePath);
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
                logger.error("Remote file not found (404): {}", siteUrl);
                throw new IllegalArgumentException("Remote file not found (404): " + siteUrl);
            } else {
                logger.error("HTTP error {} for URL: {}", code, siteUrl);
                throw new RuntimeException("HTTP error " + code + " for URL: " + siteUrl);
            }
        } catch (MalformedURLException e) {
            logger.error("Invalid URL: {}", siteUrl, e);
            throw new IllegalArgumentException("Invalid URL: " + siteUrl);
        } catch (IOException e) {
            logger.error("IO error reading remote file {}: {}", siteUrl, e.getMessage());
            throw new RuntimeException("Failed to read remote file: " + siteUrl, e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private List<File> expandGlob(String pattern) {
        logger.debug("Expanding glob pattern: {}", pattern);

        int lastSeparator = pattern.lastIndexOf(File.separator);
        String dirPath = pattern.substring(0, lastSeparator);
        String filePattern = pattern.substring(lastSeparator + 1);

        File directory = new File(dirPath);
        if (!directory.exists() || !directory.isDirectory()) {
            logger.error("Directory not found or not a directory: {}", dirPath);
            throw new IllegalArgumentException("Invalid directory: " + dirPath);
        }

        String regex = filePattern.replace(".", "\\.").replace("*", ".*").replace("?", ".");
        logger.debug("Converted glob pattern to regex: {}", regex);

        File[] allFiles = directory.listFiles();
        List<File> files = new ArrayList<>();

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

        if (files.isEmpty()) {
            logger.error("No matching files found for pattern: {} in directory: {}", pattern, dirPath);
            throw new IllegalArgumentException("No files found matching pattern: " + pattern);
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
            logger.error("IO error while reading source: {}", e.getMessage());
            throw new RuntimeException("Failed to read source", e);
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
        logger.debug("Date check for {}: from={}, to={}, result={}",
            logDateTime, from, to, result);
        return result;
    }
}
