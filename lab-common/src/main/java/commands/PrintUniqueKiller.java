package commands;

import main_classes.Person;
import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Выводит уникальные значения поля killer всех элементов в коллекции.
 */
public class PrintUniqueKiller extends Command {
    private final CollectionManager collectionManager;

    public PrintUniqueKiller(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public String getName() {
        return "print_unique_killer";
    }

    @Override
    public String getDescription() {
        return "вывести уникальные значения поля killer";
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        return validateNoArgument(params, "У print_unique_killer не должно быть аргументов!");
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);

        List<Person> unique = collectionManager.getUniqueKillers();
        if (unique.isEmpty()) {
            return CommandResponse.success("Уникальных killer нет (все null или коллекция пуста).\n");
        }

        String result = unique.stream()
                .map(Person::toString)
                .collect(Collectors.joining("\n", "Уникальные killer:\n", "\n"));
        return CommandResponse.success(result);
    }
}
