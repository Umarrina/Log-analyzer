package academy;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

public class Util {
    public static File createComprehensiveTestLog(Path tempDir) throws IOException {
        File logFile = tempDir.resolve("comprehensive.log").toFile();
        try (FileWriter writer = new FileWriter(logFile)) {
            writer.write(
                    "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"\n");
            writer.write(
                    "46.4.66.76 - - [17/May/2015:08:05:45 +0000] \"GET /downloads/product_1 HTTP/1.1\" 404 318 \"-\" \"Debian APT-HTTP/1.3 (1.0.1ubuntu2)\"\n");
            writer.write(
                    "80.91.33.133 - - [17/May/2015:09:05:32 +0000] \"GET /downloads/product_1 HTTP/1.0\" 404 340 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.16)\"\n");
            writer.write(
                    "37.26.93.214 - - [17/May/2015:08:05:52 +0000] \"GET /downloads/product_2 HTTP/1.1\" 200 3318 \"-\" \"Go 1.1 package http\"\n");
        }
        return logFile;
    }
}
