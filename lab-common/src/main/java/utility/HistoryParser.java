package utility;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Сериализует/десериализует историю команд.
 */
public class HistoryParser {

    private static final String FILE_NAME = ConfigLoader.getHistoryPath();

    private HistoryParser() {
    }

    public static void parseToList() {
    }

    public static void parseToFile(List<String> commands) {
        File file = new File(FILE_NAME);

        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for (String command : commands) {
                writer.println(command);
            }
        } catch (IOException e) {
            System.out.println("Ошибка при записи history-файла: " + e.getMessage());
        }
    }
}