package reader_manager;

import commands.Command;
import exceptions.InvalidInputException;
import main_classes.Dragon;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.DragonCreature;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * Обработчик ввода.
 */
public class InputManager {
    private static final Reader READER = new Reader();
    private static final Deque<InputSource> inputSources = new ArrayDeque<InputSource>();
    private static final Set<String> activeScripts = new HashSet<String>();
    private static boolean initialized = false;

    private InputManager() {
    }

    private static void initIfNeeded() {
        if (!initialized) {
            BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            inputSources.push(new InputSource("console", consoleReader, true));
            initialized = true;
        }
    }

    public static void startInput(CommandManager commandManager) {
        initIfNeeded();

        while (!inputSources.isEmpty()) {
            InputSource currentSource = inputSources.peek();

            try {
                String line = currentSource.readLine();

                if (line == null) {
                    closeCurrentSource();
                    continue;
                }

                if (line.trim().isEmpty()) {
                    continue;
                }

                CommandParams params = READER.getParams(line);
                params = enrichParamsIfNeeded(params, currentSource, commandManager);

                CommandResponse response = commandManager.runCommand(params);
                ResponsePrinter.print(response);

                if (response.shouldExecuteScript()) {
                    processScriptResponse(response);
                }

                if (response.shouldExit()) {
                    break;
                }
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            } catch (IOException e) {
                System.out.println("Ошибка при чтении файла: " + e.getMessage()
                        + "\nПерепроверьте, существует ли такой файл.\n");
                closeCurrentSourceSilently();
            }
        }
    }

    private static CommandParams enrichParamsIfNeeded(CommandParams params,
                                                      InputSource currentSource,
                                                      CommandManager commandManager) throws IOException {
        Command command = commandManager.getCommand(params.getCommandName());
        if (command == null) {
            return params;
        }

        if (command.requiresDragon() && !params.hasDragon()) {
            Dragon dragon = DragonCreature.createDragon(currentSource);
            return params.toBuilder()
                    .dragon(dragon)
                    .build();
        }

        return params;
    }

    private static void processScriptResponse(CommandResponse response) throws IOException {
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

    private static void closeCurrentSource() {
        InputSource source = inputSources.pop();
        try {
            if (!source.isInteractive()) {
                activeScripts.remove(source.getName());
                source.close();
            }
        } catch (IOException ignored) {
        }
    }

    private static void closeCurrentSourceSilently() {
        if (!inputSources.isEmpty()) {
            closeCurrentSource();
        }
    }
}