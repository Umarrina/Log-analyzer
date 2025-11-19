package academy.resolver;

import academy.entity.source.FileSource;
import academy.exception.LogAnalyzerException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FileResolver {

    private static final Logger logger = LogManager.getLogger(FileResolver.class);

    public List<FileSource> resolve(String path) {
        if (path.startsWith("http://") || path.startsWith("https://")) {
            return resolveRemoteFiles(path);
        } else if (path.contains("*")) {
            return resolveGlob(path);
        } else {
            return resolveLocaleFiles(path);
        }
    }

    private List<FileSource> resolveLocaleFiles(String filePath) {
        logger.info("Reading local file: {}", filePath);
        File file = new File(filePath);
        if (!file.exists()) {
            throw new LogAnalyzerException("File not found: " + filePath, 2);
        }

        if (!filePath.endsWith(".txt") && !filePath.endsWith(".log")) {
            throw new LogAnalyzerException("Unsupported file format: " + filePath, 2);
        }

        try {
            List<FileSource> sources = new ArrayList<>();
            sources.add(new FileSource(file.getName(), new FileInputStream(file)));
            return sources;
        } catch (Exception e) {
            throw new LogAnalyzerException("Failed to read file: " + filePath, 1);
        }
    }

    private List<FileSource> resolveRemoteFiles(String siteUrl) {
        List<FileSource> sources = new ArrayList<>();
        try {
            URL url = new URL(siteUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            int code = connection.getResponseCode();

            if (code == 200) {
                sources.add(new FileSource(siteUrl, connection.getInputStream()));
            } else if (code == 404) {
                throw new LogAnalyzerException("Remote file not found (404): " + siteUrl, 2);
            } else {
                throw new LogAnalyzerException("HTTP error " + code + " for URL: " + siteUrl, 1);
            }
        } catch (Exception e) {
            throw new LogAnalyzerException("Failed to resolve URL: " + siteUrl, 1);
        }
        return sources;
    }

    private List<FileSource> resolveGlob(String pattern) {
        logger.debug("Expanding glob pattern: {}", pattern);

        List<FileSource> sources = new ArrayList<>();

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

        if (allFiles != null) {
            for (File file : allFiles) {
                if (file.isFile() && file.getName().matches(regex)) {
                    if (file.getName().endsWith(".txt") || file.getName().endsWith(".log")) {
                        try {
                            logger.debug("Found matching file: {}", file.getName());
                            sources.add(new FileSource(file.getName(), new FileInputStream(file)));
                        } catch (FileNotFoundException e) {
                            logger.warn("File disappeared after listing: {}", file.getName());
                        }
                    } else {
                        logger.debug("Skipping file with unsupported extension: {}", file.getName());
                    }
                }
            }
        }

        if (sources.isEmpty()) {
            throw new LogAnalyzerException("No files found matching pattern: " + pattern, 2);
        }

        logger.info("Found {} files matching pattern: {}", sources.size(), pattern);
        return sources;
    }
}
