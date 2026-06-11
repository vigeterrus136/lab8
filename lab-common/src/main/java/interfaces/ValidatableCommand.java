package interfaces;

/**
 * Интерфейс для проверки корректности команды перед выполнением.
 */
public interface ValidatableCommand {
    /**
     * @return true если команда валидна, иначе false
     */
    boolean validate();
}