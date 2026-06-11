package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;

/**
 * Завершает программу без сохранения.
 */
public class Exit extends Command {

    @Override
    public String getName() {
        return "exit";
    }

    @Override
    public String getDescription() {
        return "завершить программу (без сохранения в файл)";
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        return validateNoArgument(params, "У exit не должно быть аргументов!");
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);
        return CommandResponse.exit("Программа завершена");
    }
}
