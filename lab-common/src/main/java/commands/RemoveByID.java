package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;
import utility.DatabaseManager;

import java.sql.SQLException;

/**
 * Удаляет элемент коллекции по его id.
 */
public class RemoveByID extends Command {
    private final CollectionManager collectionManager;
    private final DatabaseManager databaseManager;

    public RemoveByID(CollectionManager collectionManager, DatabaseManager databaseManager) {
        this.collectionManager = collectionManager;
        this.databaseManager = databaseManager;
    }

    @Override
    public String getName() {
        return "remove_by_id";
    }

    @Override
    public String getDescription() {
        return "удалить принадлежащий вам элемент из коллекции по его id";
    }

    @Override
    public String getUsage() {
        return "remove_by_id id";
    }

    @Override
    public boolean requiresArgument() {
        return true;
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        if (!params.hasArgument()) {
            return CommandResponse.error("Добавьте id, где id - число");
        }

        try {
            Long.parseLong(params.getArgument());
            return null;
        } catch (NumberFormatException e) {
            return CommandResponse.error("id должен быть числом! Введите команду ещё раз");
        }
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        Long id = Long.parseLong(params.getArgument());

        if (!collectionManager.containsId(id)) {
            return CommandResponse.success("Объект по заданному id не найден\n");
        }
        if (!collectionManager.isOwner(id, params.getLogin())) {
            return CommandResponse.error("Нельзя удалить объект другого пользователя.");
        }

        addToHistory(commandManager);
        try {
            if (!databaseManager.deleteDragonById(id, params.getLogin())) {
                return CommandResponse.error("Объект не удалён из БД: нет прав или объект отсутствует.");
            }
            collectionManager.removeById(id);
            return CommandResponse.success("Элемент с id " + id + " был удалён\n");
        } catch (SQLException e) {
            return CommandResponse.error("Ошибка удаления из БД: " + e.getMessage());
        }
    }
}
