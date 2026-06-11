package test.lab.server;

import reader_manager.CommandManager;
import utility.CollectionManager;
import utility.DatabaseConfig;
import utility.DatabaseManager;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Точка входа серверного приложения.
 */
public final class Server {
    private static final int DEFAULT_PORT = 8080;

    private Server() {
        throw new UnsupportedOperationException("This is an utility class and can not be instantiated");
    }

    public static void main(String[] args) {
        int port = parsePort(args);
        CollectionManager collectionManager = new CollectionManager();

        try (DatabaseManager databaseManager = new DatabaseManager(DatabaseConfig.fromEnvironment())) {
            databaseManager.initializeSchema();
            collectionManager.replaceAll(databaseManager.loadCollection());

            CommandManager commandManager = new CommandManager(collectionManager, databaseManager);
            new ServerApplication(port, commandManager, databaseManager).start();
        } catch (SQLException e) {
            System.out.println("Ошибка подключения к PostgreSQL: " + e.getMessage());
            System.out.println("Проверьте переменные DB_HOST/PGHOST, DB_NAME/PGDATABASE, DB_USER/PGUSER, DB_PASSWORD/PGPASSWORD.");
        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());
        }
    }

    private static int parsePort(String[] args) {
        if (args == null || args.length == 0) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("Некорректный порт, используется " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }
}
