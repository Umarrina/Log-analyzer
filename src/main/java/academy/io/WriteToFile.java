package academy.io;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class WriteToFile {
    public void writeToFile(String line, String file) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write(line);
            bw.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
