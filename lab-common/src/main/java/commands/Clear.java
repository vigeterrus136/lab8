package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;
import utility.DatabaseManager;

import java.sql.SQLException;

/**
 * Очищает коллекцию от объектов текущего пользователя.
 */
public class Clear extends Command {
    private final CollectionManager collectionManager;
    private final DatabaseManager databaseManager;

    public Clear(CollectionManager collectionManager, DatabaseManager databaseManager) {
        this.collectionManager = collectionManager;
        this.databaseManager = databaseManager;
    }

    @Override
    public String getName() {
        return "clear";
    }

    @Override
    public String getDescription() {
        return "удалить из коллекции все элементы текущего пользователя";
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        return validateNoArgument(params, "У clear не должно быть аргументов!");
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        addToHistory(commandManager);
        try {
            int deletedInDb = databaseManager.deleteOwnedDragons(params.getLogin());
            int deletedInMemory = collectionManager.removeOwnedBy(params.getLogin());
            return CommandResponse.success("Удалено ваших элементов: " + Math.min(deletedInDb, deletedInMemory) + "\n");
        } catch (SQLException e) {
            return CommandResponse.error("Ошибка очистки в БД: " + e.getMessage());
        }
    }
}
