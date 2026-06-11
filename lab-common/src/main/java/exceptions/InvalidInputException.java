package exceptions;

/**
 * Исключение для некорректного пользовательского ввода.
 */
public class InvalidInputException extends RuntimeException {
    /**
     * @param message сообщение об ошибке
     */
    public InvalidInputException(String message) {
        super(message);
    }
}