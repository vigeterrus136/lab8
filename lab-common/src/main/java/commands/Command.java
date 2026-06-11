package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;

/**
 * Класс-предок для всех команд пакета commands.
 */
public abstract class Command {

    public abstract String getName();

    public abstract String getDescription();

    public String getUsage() {
        return getName();
    }

    public boolean requiresArgument() {
        return false;
    }

    public boolean requiresDragon() {
        return false;
    }

    public CommandResponse validate(CommandParams params) {
        return null;
    }

    public abstract CommandResponse execute(CommandParams params, CommandManager commandManager);

    protected void addToHistory(CommandManager commandManager) {
        commandManager.addToHistory(getName());
    }

    protected CommandResponse validateNoArgument(CommandParams params, String message) {
        if (!params.hasArgument() && !params.hasDragon()) {
            return null;
        }
        return CommandResponse.error(message);
    }
}
