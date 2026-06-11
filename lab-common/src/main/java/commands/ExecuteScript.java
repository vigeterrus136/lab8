package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;

/**
 * Выполняет скрипт из указанного файла.
 */
public class ExecuteScript extends Command {

    @Override
    public String getName() {
        return "execute_script";
    }

    @Override
    public String getDescription() {
        return "считать и исполнить скрипт из указанного файла";
    }

    @Override
    public String getUsage() {
        return "execute_script file_name";
    }

    @Override
    public boolean requiresArgument() {
        return true;
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        if (!params.hasArgument()) {
            return CommandResponse.error("У execute_script должен быть аргумент: путь до файла!");
        }
        if (params.hasDragon()) {
            return CommandResponse.error("У execute_script должен быть аргумент: путь до файла!");
        }
        return null;
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);
        return CommandResponse.script(params.getArgument());
    }
}