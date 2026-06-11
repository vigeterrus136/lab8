package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;

/**
 * Выводит список доступных команд.
 */
public class Help extends Command {

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public String getDescription() {
        return "вывести справку по доступным командам";
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        return validateNoArgument(params, "У help не должно быть аргументов!");
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);
        return CommandResponse.success(commandManager.buildHelpMessage());
    }
}