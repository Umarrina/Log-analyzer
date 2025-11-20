package academy.io;

import academy.exception.LogAnalyzerException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WriteToFile {

    private static final Logger logger = LogManager.getLogger(WriteToFile.class);

    public void writeToFile(String line, String filePath) {
        logger.debug("Writing to file: {}", filePath);

        Path file = Path.of(filePath);
        if (Files.exists(file)) {
            throw new LogAnalyzerException("Output file already exists: " + filePath, 2);
        }

        Path parentDir = file.getParent();
        if (parentDir != null) {
            try {
                Files.createDirectories(parentDir);
                logger.debug("Created directory: {}", parentDir);
            } catch (IOException e) {
                throw new LogAnalyzerException("Cannot create directory: " + parentDir.toAbsolutePath(), 2);
            }
            if (!Files.isWritable(parentDir)) {
                throw new LogAnalyzerException("Cannot write to directory: " + parentDir.toAbsolutePath(), 2);
            }
        }

        try (BufferedWriter bw = new BufferedWriter(Files.newBufferedWriter(file))) {
            bw.write(line);
            bw.flush();
            logger.debug("Successfully wrote to file: {}", filePath);
        } catch (IOException e) {
            logger.error("IO error writing to file {}: {}", filePath, e.getMessage());
            throw new LogAnalyzerException("Failed to write to file: " + e.getMessage(), 1);
        }
    }
}
