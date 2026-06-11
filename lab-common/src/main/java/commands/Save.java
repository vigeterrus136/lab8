package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;

/**
 * Команда оставлена для совместимости, но файловое сохранение отключено.
 */
public class Save extends Command {
    @Override
    public String getName() {
        return "save";
    }

    @Override
    public String getDescription() {
        return "отключена: коллекция хранится в PostgreSQL";
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        return validateNoArgument(params, "У save не должно быть аргументов!");
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);
        return CommandResponse.error("Команда save отключена: коллекция хранится в PostgreSQL.");
    }
}
