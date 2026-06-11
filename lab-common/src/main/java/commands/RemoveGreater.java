package commands;

import main_classes.Dragon;
import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;
import utility.DatabaseManager;

import java.sql.SQLException;
import java.util.List;

/**
 * Удаляет из коллекции все принадлежащие пользователю элементы, превышающие заданный.
 */
public class RemoveGreater extends Command {
    private final CollectionManager collectionManager;
    private final DatabaseManager databaseManager;

    public RemoveGreater(CollectionManager collectionManager, DatabaseManager databaseManager) {
        this.collectionManager = collectionManager;
        this.databaseManager = databaseManager;
    }

    @Override
    public String getName() {
        return "remove_greater";
    }

    @Override
    public String getDescription() {
        return "удалить из коллекции все ваши элементы, превышающие заданный";
    }

    @Override
    public boolean requiresDragon() {
        return true;
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        if (params.hasArgument()) {
            return CommandResponse.error("Команда remove_greater вводится без аргументов.");
        }
        if (!params.hasDragon()) {
            return CommandResponse.error("Не создан объект Dragon для remove_greater.");
        }
        return null;
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        Dragon dragon = params.getDragon();
        addToHistory(commandManager);

        List<Long> idsToRemove = collectionManager.getIdsGreaterThan(dragon, params.getLogin());
        int removed = 0;
        for (Long id : idsToRemove) {
            try {
                if (databaseManager.deleteDragonById(id, params.getLogin())) {
                    collectionManager.removeById(id);
                    removed++;
                }
            } catch (SQLException e) {
                return CommandResponse.error("Ошибка удаления из БД: " + e.getMessage());
            }
        }

        return CommandResponse.success("Удалено ваших элементов: " + removed);
    }
}
