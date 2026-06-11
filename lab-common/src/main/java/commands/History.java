package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;

import java.util.List;

/**
 * Показывает последние 12 введённых команд.
 */
public class History extends Command {

    @Override
    public String getName() {
        return "history";
    }

    @Override
    public String getDescription() {
        return "вывести последние 12 команд (без аргументов)";
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        return validateNoArgument(params, "У history не должно быть аргументов!");
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);

        List<String> history = commandManager.getRecentHistory(12);
        StringBuilder builder = new StringBuilder();
        builder.append("\n");

        for (String commandName : history) {
            builder.append(commandName).append("\n");
        }

        builder.append("\n");
        return CommandResponse.success(builder.toString());
    }
}