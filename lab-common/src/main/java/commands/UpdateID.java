package commands;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;
import utility.DatabaseManager;

import java.sql.SQLException;

/**
 * Обновляет элемент коллекции по id.
 */
public class UpdateID extends Command {
    private final CollectionManager collectionManager;
    private final DatabaseManager databaseManager;

    public UpdateID(CollectionManager collectionManager, DatabaseManager databaseManager) {
        this.collectionManager = collectionManager;
        this.databaseManager = databaseManager;
    }

    @Override
    public String getName() {
        return "update";
    }

    @Override
    public String getDescription() {
        return "обновить значение принадлежащего вам элемента коллекции, id которого равен заданному";
    }

    @Override
    public String getUsage() {
        return "update id";
    }

    @Override
    public boolean requiresArgument() {
        return true;
    }

    @Override
    public boolean requiresDragon() {
        return true;
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        if (!params.hasArgument()) {
            return CommandResponse.error("Команда update должна быть введена в формате: update {id}(числом)");
        }

        try {
            Long.parseLong(params.getArgument());
        } catch (NumberFormatException e) {
            return CommandResponse.error("id должен быть числом.");
        }

        if (!params.hasDragon()) {
            return CommandResponse.error("Команда update должна быть введена в формате: update {id}(числом)");
        }

        return null;
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        Long id = Long.parseLong(params.getArgument());

        if (!collectionManager.containsId(id)) {
            return CommandResponse.success("Элемент с id = " + id + " не найден.");
        }
        if (!collectionManager.isOwner(id, params.getLogin())) {
            return CommandResponse.error("Нельзя изменить объект другого пользователя.");
        }

        addToHistory(commandManager);
        try {
            boolean updatedInDb = databaseManager.updateDragon(id, params.getDragon(), params.getLogin());
            if (!updatedInDb) {
                return CommandResponse.error("Объект не изменён в БД: нет прав или объект отсутствует.");
            }
            boolean updatedInMemory = collectionManager.update(id, params.getDragon());
            if (!updatedInMemory) {
                return CommandResponse.error("Объект изменён в БД, но не обновлён в памяти сервера. Перезапустите сервер для синхронизации.");
            }
            return CommandResponse.success("Объект под id " + id + " был изменён.\n");
        } catch (SQLException e) {
            return CommandResponse.error("Ошибка изменения в БД: " + e.getMessage());
        }
    }
}
