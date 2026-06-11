package commands;

import main_classes.Dragon;
import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;

import java.util.Optional;

/**
 * Выводит любой объект из коллекции, значение поля character которого является максимальным.
 */
public class MaxByCharacter extends Command {
    private final CollectionManager collectionManager;

    public MaxByCharacter(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public String getName() {
        return "max_by_character";
    }

    @Override
    public String getDescription() {
        return "вывести любой объект с максимальным character";
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        return validateNoArgument(params, "У max_by_character не должно быть аргументов!");
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);

        Optional<Dragon> result = collectionManager.maxByCharacter();
        if (!result.isPresent()) {
            return CommandResponse.success("Коллекция пуста или у всех элементов character = null.\n");
        }

        return CommandResponse.success("Найден элемент:\n" + result.get());
    }
}
