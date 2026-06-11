package commands;

import main_classes.Dragon;
import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.CollectionManager;
import utility.DatabaseManager;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Добавляет элемент в коллекцию, если он меньше минимального.
 */
public class AddIfMin extends Command {
    private final CollectionManager collectionManager;
    private final DatabaseManager databaseManager;

    public AddIfMin(CollectionManager collectionManager, DatabaseManager databaseManager) {
        this.collectionManager = collectionManager;
        this.databaseManager = databaseManager;
    }

    @Override
    public String getName() {
        return "add_if_min";
    }

    @Override
    public String getDescription() {
        return "добавить новый элемент, если он меньше минимального";
    }

    @Override
    public boolean requiresDragon() {
        return true;
    }

    @Override
    public CommandResponse validate(CommandParams params) {
        if (params.hasArgument()) {
            return CommandResponse.error("Команда add_if_min вводится без аргументов.");
        }
        if (!params.hasDragon()) {
            return CommandResponse.error("Не создан объект Dragon для add_if_min.");
        }
        return null;
    }

    @Override
    public CommandResponse execute(CommandParams params, CommandManager commandManager) {
        Dragon dragon = params.getDragon();
        addToHistory(commandManager);

        Optional<Dragon> minDragon = collectionManager.min();
        if (minDragon.isPresent() && dragon.compareTo(minDragon.get()) >= 0) {
            return CommandResponse.success("Элемент не добавлен, так как он больше или равен минимальному.");
        }

        try {
            Dragon saved = databaseManager.insertDragon(dragon, params.getLogin());
            if (!collectionManager.addLoaded(saved)) {
                return CommandResponse.error("Объект сохранён в БД, но не добавлен в память сервера. Перезапустите сервер для синхронизации.");
            }
            return CommandResponse.success("Элемент добавлен, так как он меньше минимального или коллекция пуста. id: " + saved.getId());
        } catch (SQLException e) {
            return CommandResponse.error("Ошибка добавления в БД: " + e.getMessage());
        }
    }
}
