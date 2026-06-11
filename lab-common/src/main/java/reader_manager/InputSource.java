package reader_manager;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;

/**
 * Источник ввода для CLI: консоль или скрипт.
 */
public class InputSource implements Closeable {
    private final String name;
    private final BufferedReader reader;
    private final boolean interactive;

    public InputSource(String name, BufferedReader reader, boolean interactive) {
        this.name = name;
        this.reader = reader;
        this.interactive = interactive;
    }

    public String getName() {
        return name;
    }

    public boolean isInteractive() {
        return interactive;
    }

    public String readLine() throws IOException {
        return reader.readLine();
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}