package test.lab.server;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.DatabaseManager;

import java.sql.SQLException;

/**
 * Модуль обработки полученных команд.
 */
public class CommandProcessor {
    private final CommandManager commandManager;
    private final DatabaseManager databaseManager;

    public CommandProcessor(CommandManager commandManager, DatabaseManager databaseManager) {
        this.commandManager = commandManager;
        this.databaseManager = databaseManager;
    }

    /**
     * Выполняет команду клиента на сервере.
     *
     * @param params параметры команды
     * @return ответ для клиента
     */
    public CommandResponse process(CommandParams params) {
        if (isEmpty(params)) {
            return CommandResponse.error("Пустой запрос.");
        }
        return execute(params);
    }

    private boolean isEmpty(CommandParams params) {
        return params == null || params.getCommandName() == null;
    }

    private CommandResponse execute(CommandParams params) {
        try {
            if ("register".equals(params.getCommandName())) {
                return register(params);
            }
            if ("login".equals(params.getCommandName())) {
                return login(params);
            }
            if (!params.hasCredentials()) {
                return CommandResponse.error("Команда запрещена: пользователь не авторизован.");
            }
            if (!databaseManager.authenticate(params.getLogin(), params.getPassword())) {
                return CommandResponse.error("Неверный логин или пароль.");
            }
            if ("save".equals(params.getCommandName())) {
                return CommandResponse.error("Команда save отключена: коллекция хранится в PostgreSQL.");
            }
            if ("exit".equals(params.getCommandName())) {
                return CommandResponse.error("Команда exit завершает только клиентское приложение.");
            }
            return commandManager.runCommand(params);
        } catch (SQLException e) {
            return CommandResponse.error("Ошибка работы с БД: " + e.getMessage());
        } catch (RuntimeException e) {
            return CommandResponse.error("Ошибка выполнения команды на сервере: " + e.getMessage());
        }
    }

    private CommandResponse register(CommandParams params) throws SQLException {
        if (!params.hasCredentials()) {
            return CommandResponse.error("Для регистрации нужны логин и пароль.");
        }
        if (databaseManager.register(params.getLogin(), params.getPassword())) {
            return CommandResponse.success("Пользователь зарегистрирован и авторизован.");
        }
        return CommandResponse.error("Пользователь с таким логином уже существует или введены пустые данные.");
    }

    private CommandResponse login(CommandParams params) throws SQLException {
        if (!params.hasCredentials()) {
            return CommandResponse.error("Для входа нужны логин и пароль.");
        }
        if (databaseManager.authenticate(params.getLogin(), params.getPassword())) {
            return CommandResponse.success("Авторизация успешна.");
        }
        return CommandResponse.error("Неверный логин или пароль.");
    }
}
