package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;

/**
 * Выводит все элементы коллекции в строковом представлении.
 */
public class Show extends Command {
    private final CollectionManager collectionManager;

    public Show(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public String getName() {
        return "show";
    }

    @Override
    public String getDescription() {
        return "вывести в стандартный поток вывода все элементы коллекции";
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        return validateNoArgument(params, "У show не должно быть аргументов!");
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);

        if (collectionManager.isEmpty()) {
            return CommandResponse.success("Коллекция пуста!\n");
        }

        return CommandResponse.collection("Элементы коллекции:", collectionManager.getSorted());
    }
}
