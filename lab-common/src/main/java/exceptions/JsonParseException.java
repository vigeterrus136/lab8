package exceptions;
/**
 * Ошибка разбора JSON.
 */
public class JsonParseException extends RuntimeException {
    /**
     * @param message сообщение об ошибке
     */
    public JsonParseException(String message) {
        super(message);
    }
}