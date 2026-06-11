package commands;

import main_classes.Dragon;
import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;

import java.util.List;

/**
 * Выводит элементы, значение поля name которых содержит заданную подстроку.
 */
public class FilterContainsName extends Command {
    private final CollectionManager collectionManager;

    public FilterContainsName(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public String getName() {
        return "filter_contains_name";
    }

    @Override
    public String getDescription() {
        return "вывести элементы, name которых содержит подстроку";
    }

    @Override
    public String getUsage() {
        return "filter_contains_name name";
    }

    @Override
    public boolean requiresArgument() {
        return true;
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        if (!params.hasArgument()) {
            return CommandResponse.error("У filter_contains_name должен быть аргумент: подстрока!");
        }
        if (params.hasDragon()) {
            return CommandResponse.error("У filter_contains_name должен быть аргумент: подстрока!");
        }
        return null;
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        String substring = params.getArgument();
        List<Dragon> found = collectionManager.filterByNameContains(substring);
        addToHistory(commandManager);

        if (found.isEmpty()) {
            return CommandResponse.success("Совпадений не найдено.\n");
        }

        return CommandResponse.collection("Найденные элементы:", found);
    }
}
