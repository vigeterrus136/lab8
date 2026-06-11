package test.lab.client;

import exceptions.InvalidInputException;
import main_classes.Dragon;
import reader_manager.InputSource;
import reader_manager.Reader;
import reader_manager.ResponsePrinter;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.DragonCreature;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * Интерактивное клиентское приложение.
 */
public class ClientApplication {
    private static final Set<String> COMMANDS_WITH_DRAGON = new HashSet<String>(Arrays.asList(
            "add", "update", "add_if_min", "remove_greater"
    ));

    private final Reader reader = new Reader();
    private final Deque<InputSource> inputSources = new ArrayDeque<InputSource>();
    private final Set<String> activeScripts = new HashSet<String>();
    private final DatagramCommandClient networkClient;
    private String login;
    private String password;

    public ClientApplication(DatagramCommandClient networkClient) {
        this.networkClient = networkClient;
    }

    public void start() {
        InputSource consoleSource = new InputSource(
                "console",
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                true
        );
        inputSources.push(consoleSource);

        try {
            authenticate(consoleSource);
        } catch (IOException e) {
            System.out.println("Авторизация невозможна: " + e.getMessage());
            return;
        }

        while (!inputSources.isEmpty()) {
            InputSource currentSource = inputSources.peek();

            try {
                if (currentSource.isInteractive()) {
                    System.out.print("> ");
                }

                String line = currentSource.readLine();
                if (line == null) {
                    closeCurrentSource();
                    continue;
                }

                if (line.trim().isEmpty()) {
                    continue;
                }

                CommandParams params = reader.getParams(line);
                if ("exit".equals(params.getCommandName())) {
                    System.out.println("Клиент завершён.");
                    break;
                }

                params = enrichParamsIfNeeded(params, currentSource);
                params = addCredentials(params);
                CommandResponse response = networkClient.send(params);
                ResponsePrinter.print(response);

                if (response.shouldExecuteScript()) {
                    processScriptResponse(response);
                }
            } catch (SocketTimeoutException e) {
                System.out.println("Сервер временно недоступен. Проверьте, запущен ли сервер, и повторите команду.");
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            } catch (IOException e) {
                System.out.println("Ошибка ввода-вывода: " + e.getMessage());
                if (!currentSource.isInteractive()) {
                    closeCurrentSourceSilently();
                }
            }
        }
    }

    private void authenticate(InputSource consoleSource) throws IOException {
        while (true) {
            System.out.println("Выберите действие: login - войти, register - зарегистрироваться");
            System.out.print("Действие: ");
            String action = consoleSource.readLine();
            if (action == null) {
                throw new IOException("ввод завершён");
            }
            action = action.trim().toLowerCase();
            if (!"login".equals(action) && !"register".equals(action)) {
                System.out.println("Введите login или register.");
                continue;
            }

            System.out.print("Логин: ");
            String enteredLogin = consoleSource.readLine();
            System.out.print("Пароль: ");
            String enteredPassword = consoleSource.readLine();

            CommandParams params = CommandParams.builder()
                    .commandName(action)
                    .login(enteredLogin)
                    .password(enteredPassword)
                    .build();
            CommandResponse response = networkClient.send(params);
            ResponsePrinter.print(response);

            if (response.isSuccess()) {
                this.login = enteredLogin;
                this.password = enteredPassword;
                return;
            }
        }
    }

    private CommandParams enrichParamsIfNeeded(CommandParams params, InputSource currentSource) throws IOException {
        if (COMMANDS_WITH_DRAGON.contains(params.getCommandName()) && !params.hasDragon()) {
            Dragon dragon = DragonCreature.createDragon(currentSource);
            return params.toBuilder()
                    .dragon(dragon)
                    .build();
        }
        return params;
    }

    private CommandParams addCredentials(CommandParams params) {
        return params.toBuilder()
                .login(login)
                .password(password)
                .build();
    }

    private void processScriptResponse(CommandResponse response) throws IOException {
        String rawPath = response.getScriptFile();
        File file = new File(rawPath);

        if (!file.exists()) {
            ResponsePrinter.print(CommandResponse.error("Ошибка: файл не существует."));
            return;
        }

        String canonicalPath = file.getCanonicalPath();
        if (activeScripts.contains(canonicalPath)) {
            ResponsePrinter.print(CommandResponse.error("Ай-ай-ай, рекурсия!"));
            return;
        }

        BufferedReader scriptReader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)
        );
        activeScripts.add(canonicalPath);
        inputSources.push(new InputSource(canonicalPath, scriptReader, false));
    }

    private void closeCurrentSource() {
        InputSource source = inputSources.pop();
        try {
            if (!source.isInteractive()) {
                activeScripts.remove(source.getName());
                source.close();
            }
        } catch (IOException ignored) {
        }
    }

    private void closeCurrentSourceSilently() {
        if (!inputSources.isEmpty()) {
            closeCurrentSource();
        }
    }
}
