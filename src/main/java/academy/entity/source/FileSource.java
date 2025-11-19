package academy.entity.source;

import java.io.InputStream;

public class FileSource {
    private final String name;
    private final InputStream inputStream;

    public FileSource(String name, InputStream inputStream) {
        this.name = name;
        this.inputStream = inputStream;
    }

    public String getName() {
        return name;
    }

    public InputStream getInputStream() {
        return inputStream;
    }
}
