package utility;

/**
 * Управляет переменными окружения приложения.
 */
public class ConfigLoader {

    /**
     * Имя переменной окружения, в которой должен быть путь к JSON-файлу коллекции.
     */
    public static final String ENV_VAR = "DRAGON_FILE";

    /**
     * Имя переменной окружения для файла истории.
     */
    public static final String HISTORY_ENV_VAR = "HISTORY_FILE";

    /**
     * Возвращает путь к JSON-файлу коллекции из переменной окружения {@link #ENV_VAR}.
     *
     * @return путь к json или null, если переменная не задана
     */
    public static String getJsonPath() {
        String jsonPath = System.getenv(ENV_VAR);
        if (jsonPath == null || jsonPath.isEmpty()) {
            return null;
        }
        return jsonPath;
    }

    /**
     * Возвращает путь к файлу истории (необязательная часть).
     *
     * @return путь к history-файлу
     */
    public static String getHistoryPath() {
        String path = System.getenv(HISTORY_ENV_VAR);
        if (path == null || path.isEmpty()) {
            path = "history.txt";
        }
        return path;
    }
}