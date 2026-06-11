package commands;

import main_classes.Dragon;
import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;
import utility.DatabaseManager;

import java.sql.SQLException;

/**
 * Добавляет элемент в коллекцию.
 */
public class Add extends Command {
    private final CollectionManager collectionManager;
    private final DatabaseManager databaseManager;

    public Add(CollectionManager collectionManager, DatabaseManager databaseManager) {
        this.collectionManager = collectionManager;
        this.databaseManager = databaseManager;
    }

    @Override
    public String getName() {
        return "add";
    }

    @Override
    public String getDescription() {
        return "добавить новый элемент в коллекцию";
    }

    @Override
    public boolean requiresDragon() {
        return true;
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        if (params.hasArgument()) {
            return CommandResponse.error("Команда add вводится без аргументов.");
        }
        if (!params.hasDragon()) {
            return CommandResponse.error("Не создан объект Dragon для add.");
        }
        return null;
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        Dragon dragon = params.getDragon();
        addToHistory(commandManager);

        try {
            Dragon saved = databaseManager.insertDragon(dragon, params.getLogin());
            if (!collectionManager.addLoaded(saved)) {
                return CommandResponse.error("Объект сохранён в БД, но не добавлен в память сервера. Перезапустите сервер для синхронизации.");
            }
            return CommandResponse.success("Dragon успешно добавлен. Его id: " + saved.getId());
        } catch (SQLException e) {
            return CommandResponse.error("Ошибка добавления в БД: " + e.getMessage());
        }
    }
}
