package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;

/**
 * Выводит информацию о коллекции: размер, дату инициализации и тип коллекции.
 */
public class Info extends Command {
    private final CollectionManager collectionManager;

    public Info(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public String getName() {
        return "info";
    }

    @Override
    public String getDescription() {
        return "вывести в стандартный поток вывода информацию о коллекции";
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        return validateNoArgument(params, "У info не должно быть аргументов!");
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);

        String message = "Информация о коллекции:\n"
                + "Тип коллекции: " + collectionManager.getCollectionType()
                + "\nКоличество элементов: " + collectionManager.size()
                + "\nДата инициализации: " + collectionManager.getInitTime();

        return CommandResponse.success(message);
    }
}