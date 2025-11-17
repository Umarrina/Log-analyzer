package academy.io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class WriteToFile {
    public void writeToFile(String line, String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            throw new IllegalArgumentException("Output file already exists: " + filePath);
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write(line);
            bw.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
