package academy.io;

import academy.entity.LogEntity;
import academy.entity.statistics.Statistics;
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
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReadFromFile {

    private StatisticsAggregator statisticsAggregator;
    private LogParser logParser = new LogParser();
    private Statistics statistics;
    private ZonedDateTime from;
    private ZonedDateTime to;

    public Statistics readSources(List<String> files, String from, String to) {
        statisticsAggregator = new StatisticsAggregator();

        if (from != null && !from.trim().isEmpty()) {
            this.from = LocalDate.parse(from).atStartOfDay(ZoneOffset.UTC);
        }
        if (to != null && !to.trim().isEmpty()) {
            this.to = LocalDate.parse(to).atTime(23, 59, 59).atZone(ZoneOffset.UTC);
        }

        if (this.from != null && this.to != null && this.from.isAfter(this.to)) {
            throw new IllegalArgumentException("From date cannot be after to date");
        }

        for (String file : files) {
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
                throw new IllegalArgumentException("Invalid source: " + file);
            }
        }
        statistics = statisticsAggregator.buildStatistics(files);
        return statistics;
    }

    private void readLocaleFiles(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("File not found: " + filePath);
        }
        try {
            processSource(new FileReader(file));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private void readRemoteFiles(String siteUrl) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(siteUrl);
            connection = (HttpURLConnection) url.openConnection();
            int code = connection.getResponseCode();
            if (code != 200) {
                if (code == 404) {
                    throw new IllegalArgumentException("Invalid site url: " + siteUrl);
                } else {
                    // TODO Логирование
                }
            }
            processSource(new InputStreamReader(connection.getInputStream()));
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private List<File> expandGlob(String pattern) {
        int lastSeparator = pattern.lastIndexOf(File.separator);
        String dirPath = pattern.substring(0, lastSeparator);
        String filePattern = pattern.substring(lastSeparator + 1);

        File directory = new File(dirPath);
        if (!directory.exists() || !directory.isDirectory()) {
            throw new IllegalArgumentException("Invalid directory: " + dirPath);
        }

        String regex = filePattern.replace(".", "\\.").replace("*", ".*").replace("?", ".");

        File[] allFiles = directory.listFiles();
        List<File> files = new ArrayList<>();

        for (File file : allFiles) {
            if (file.isFile() && file.getName().matches(regex)) {
                if (file.getName().endsWith(".txt") || file.getName().endsWith(".log")) {
                    files.add(file);
                }
            }
        }

        if (files.isEmpty()) {
            throw new IllegalArgumentException("Invalid directory: " + dirPath);
        }

        return files;
    }

    private void processSource(Reader reader) {
        try (BufferedReader bf = new BufferedReader(reader)) {
            String line;
            while ((line = bf.readLine()) != null) {
                LogEntity log = logParser.parseStringToLogEntity(line);
                if (checkDateLog(log.getZonedDateTime())) {
                    statisticsAggregator.processLog(log);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (IllegalArgumentException e) {
            // TODO логирование
        }
    }

    private boolean checkDateLog(ZonedDateTime logDateTime) {
        if (from == null && to == null) {
            return true;
        } else if (from != null && to == null) {
            return !logDateTime.isBefore(from);
        } else if (from == null && to != null) {
            return !logDateTime.isAfter(to);
        } else {
            return !logDateTime.isBefore(from) && !logDateTime.isAfter(to);
        }
    }
}
