package academy.resolver;

import academy.entity.source.FileSource;
import academy.exception.LogAnalyzerException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FileResolver {

    private static final Logger logger = LogManager.getLogger(FileResolver.class);
    private static final String httpPattern = "http://";
    private static final String httpsPattern = "https://";

    public List<FileSource> resolve(String path) {
        if (path.startsWith(httpPattern) || path.startsWith(httpsPattern)) {
            return resolveRemoteFiles(path);
        } else if (path.contains("*")) {
            return resolveGlob(path);
        } else {
            return resolveLocaleFiles(path);
        }
    }

    private List<FileSource> resolveLocaleFiles(String filePath) {
        logger.info("Reading local file: {}", filePath);
        Path file = Path.of(filePath);
        if (!Files.exists(file)) {
            throw new LogAnalyzerException("File not found: " + filePath, 2);
        }

        if (!filePath.endsWith(".txt") && !filePath.endsWith(".log")) {
            throw new LogAnalyzerException("Unsupported file format: " + filePath, 2);
        }

        try {
            List<FileSource> sources = new ArrayList<>();
            Path fileName = file.getFileName();
            if (fileName == null) {
                throw new LogAnalyzerException("Invalid file path: " + filePath, 2);
            }
            sources.add(new FileSource(fileName.toString(), Files.newInputStream(file)));
            return sources;
        } catch (FileNotFoundException e) {
            throw new LogAnalyzerException("File not found: " + filePath, 2);
        } catch (SecurityException e) {
            throw new LogAnalyzerException("Access denied to file: " + filePath, 2);
        } catch (IOException e) {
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
        } catch (MalformedURLException e) {
            throw new LogAnalyzerException("Invalid URL: " + siteUrl, 2);
        } catch (IOException e) {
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

        Path directory = Path.of(dirPath);
        if (!Files.exists(directory) || !Files.isDirectory(directory)) {
            throw new LogAnalyzerException("Directory not found: " + dirPath, 2);
        }

        String regex = filePattern.replace(".", "\\.").replace("*", ".*").replace("?", ".");
        logger.debug("Converted glob pattern to regex: {}", regex);

        try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(directory)) {
            for (Path path : directoryStream) {
                if (Files.isRegularFile(path)) {
                    Path fileNamePath = path.getFileName();
                    if (fileNamePath == null) {
                        continue;
                    }
                    String fileName = fileNamePath.toString();
                    if (fileName.matches(regex)) {
                        if (fileName.endsWith(".txt") || fileName.endsWith(".log")) {
                            try {
                                logger.debug("Found matching file: {}", fileName);
                                sources.add(new FileSource(fileName, Files.newInputStream(path)));
                            } catch (IOException e) {
                                logger.warn("File disappeared after listing: {}", fileName);
                            }
                        } else {
                            logger.debug("Skipping file with unsupported extension: {}", fileName);
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new LogAnalyzerException("Failed to read directory: " + dirPath, 1);
        }

        if (sources.isEmpty()) {
            throw new LogAnalyzerException("No files found matching pattern: " + pattern, 2);
        }

        logger.info("Found {} files matching pattern: {}", sources.size(), pattern);
        return sources;
    }
}
