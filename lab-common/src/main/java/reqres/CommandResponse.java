package reqres;

import main_classes.Dragon;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Единый сериализуемый объект ответа от команды.
 * <p></p>
 * Команда ничего не печатает сама: она формирует response,
 * а инициатор запроса сам решает, как его парсить и отображать.
 */
public class CommandResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;
    private final boolean shouldExit;
    private final String scriptFile;
    private final List<Dragon> collection;

    private CommandResponse(boolean success,
                            String message,
                            boolean shouldExit,
                            String scriptFile,
                            List<Dragon> collection) {
        this.success = success;
        this.message = message;
        this.shouldExit = shouldExit;
        this.scriptFile = scriptFile;
        this.collection = copyCollection(collection);
    }

    public static CommandResponse success(String message) {
        return new CommandResponse(true, message, false, null, null);
    }

    public static CommandResponse collection(String message, List<Dragon> collection) {
        return new CommandResponse(true, message, false, null, collection);
    }

    public static CommandResponse error(String message) {
        return new CommandResponse(false, message, false, null, null);
    }

    public static CommandResponse exit(String message) {
        return new CommandResponse(true, message, true, null, null);
    }

    public static CommandResponse script(String scriptFile) {
        return new CommandResponse(true, null, false, scriptFile, null);
    }

    private static List<Dragon> copyCollection(List<Dragon> source) {
        if (source == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<Dragon>(source));
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public boolean shouldExit() {
        return shouldExit;
    }

    public String getScriptFile() {
        return scriptFile;
    }

    public List<Dragon> getCollection() {
        return collection;
    }

    public boolean hasMessage() {
        return message != null && !message.isEmpty();
    }

    public boolean shouldExecuteScript() {
        return scriptFile != null && !scriptFile.isEmpty();
    }

    public boolean hasCollection() {
        return collection != null && !collection.isEmpty();
    }
}
