package reader_manager;

import commands.Add;
import commands.AddIfMin;
import commands.Clear;
import commands.Command;
import commands.ExecuteScript;
import commands.FilterContainsName;
import commands.Help;
import commands.History;
import commands.Info;
import commands.MaxByCharacter;
import commands.PrintUniqueKiller;
import commands.RemoveByID;
import commands.RemoveGreater;
import commands.Show;
import commands.UpdateID;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;
import utility.DatabaseManager;
import utility.HistoryParser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Класс, отвечающий за выполнение команд на сервере.
 */
public class CommandManager {
    private final Map<String, Command> commands = new LinkedHashMap<String, Command>();
    private final CollectionManager collectionManager;
    private final DatabaseManager databaseManager;
    private final List<String> commandHistory = new ArrayList<String>();

    public CommandManager(CollectionManager collectionManager, DatabaseManager databaseManager) {
        this.collectionManager = collectionManager;
        this.databaseManager = databaseManager;

        register(new Help());
        register(new Info(collectionManager));
        register(new Show(collectionManager));
        register(new Add(collectionManager, databaseManager));
        register(new UpdateID(collectionManager, databaseManager));
        register(new RemoveByID(collectionManager, databaseManager));
        register(new Clear(collectionManager, databaseManager));
        register(new ExecuteScript());
        register(new AddIfMin(collectionManager, databaseManager));
        register(new RemoveGreater(collectionManager, databaseManager));
        register(new History());
        register(new MaxByCharacter(collectionManager));
        register(new FilterContainsName(collectionManager));
        register(new PrintUniqueKiller(collectionManager));
    }

    private void register(Command command) {
        commands.put(command.getName(), command);
    }

    public CommandResponse runCommand(CommandParams params) {
        if (params == null || params.getCommandName() == null) {
            return CommandResponse.error("Неизвестная команда. Используйте help.");
        }

        Command command = commands.get(params.getCommandName());
        if (command == null) {
            return CommandResponse.error("Такой команды нет! Используйте команду help, чтобы посмотреть список команд");
        }

        CommandResponse validationResponse = command.validate(params);
        if (validationResponse != null) {
            return validationResponse;
        }

        return command.execute(params, this);
    }

    public Command getCommand(String commandName) {
        return commands.get(commandName);
    }

    public Map<String, Command> getCommands() {
        return Collections.unmodifiableMap(commands);
    }

    public String buildHelpMessage() {
        StringBuilder builder = new StringBuilder();
        builder.append("login/register выполняются при запуске клиента.\n");
        for (Command command : commands.values()) {
            builder.append(command.getUsage())
                    .append(" : ")
                    .append(command.getDescription())
                    .append("\n");
        }
        return builder.toString();
    }

    public String saveCollection() {
        return "Коллекция хранится в PostgreSQL. Команда save отключена.";
    }

    public synchronized void addToHistory(String commandName) {
        commandHistory.add(commandName);
        HistoryParser.parseToFile(commandHistory);
    }

    public synchronized List<String> getRecentHistory(int limit) {
        List<String> recent = new ArrayList<String>();
        int startIndex = Math.max(0, commandHistory.size() - limit);
        for (int i = commandHistory.size() - 1; i >= startIndex; --i) {
            recent.add(commandHistory.get(i));
        }
        return recent;
    }

    public CollectionManager getCollectionManager() {
        return collectionManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
}
