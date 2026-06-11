package reader_manager;

import exceptions.InvalidInputException;
import reqres.CommandParams;

/**
 * Обработчик команд: парсит строку и превращает её в объект параметров.
 */
public class Reader {

    /**
     * Обрабатывает введённую строку команды.
     *
     * @param read строка, введённая пользователем/в скрипте
     * @return объект параметров команды
     * @throws InvalidInputException если команда введена в неверном формате
     */
    public CommandParams getParams(String read) throws InvalidInputException {
        if (read == null) {
            throw new InvalidInputException("Пустая команда.");
        }

        String trimmed = read.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidInputException("Пустая команда.");
        }

        String[] line = trimmed.split("\\s+");
        String command = line[0];

        switch (command) {
            case "help":
            case "info":
            case "show":
            case "add":
            case "clear":
            case "exit":
            case "add_if_min":
            case "remove_greater":
            case "history":
            case "max_by_character":
            case "print_unique_killer":
                if (line.length == 1) {
                    return buildParams(command, null, read);
                }
                throw new InvalidInputException("Команда " + command + " не должна иметь аргументов.");

            case "update":
                if (line.length == 2) {
                    return buildParams(command, line[1], read);
                }
                throw new InvalidInputException("Команда update должна быть введена в формате: update id");

            case "remove_by_id":
                if (line.length == 2) {
                    return buildParams(command, line[1], read);
                }
                throw new InvalidInputException("Команда remove_by_id должна быть введена в формате: remove_by_id id");

            case "filter_contains_name":
                if (trimmed.length() <= "filter_contains_name".length()) {
                    throw new InvalidInputException("Необходимо указать подстроку для поиска.");
                }
                return buildParams(command, trimmed.substring("filter_contains_name".length()).trim(), read);

            case "execute_script":
                if (trimmed.length() <= "execute_script".length()) {
                    throw new InvalidInputException("Необходимо указать имя файла скрипта.");
                }
                return buildParams(command, trimmed.substring("execute_script".length()).trim(), read);

            default:
                throw new InvalidInputException("Неизвестная команда. Используйте help.");
        }
    }

    private CommandParams buildParams(String command, String argument, String rawInput) {
        return CommandParams.builder()
                .commandName(command)
                .argument(argument)
                .rawInput(rawInput)
                .build();
    }
}