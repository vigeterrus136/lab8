package test.lab.client;

import test.lab.client.gui.GuiClientApplication;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Точка входа клиентского приложения.
 */
public final class Client {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;

    private Client() {
        throw new UnsupportedOperationException("This is an utility class and can not be instantiated");
    }

    public static void main(String[] args) {
        boolean consoleMode = hasFlag(args, "--console");
        List<String> positional = positionalArgs(args);
        String host = positional.size() > 0 ? positional.get(0) : DEFAULT_HOST;
        int port = parsePort(positional);

        try {
            DatagramCommandClient networkClient = new DatagramCommandClient(host, port);
            if (consoleMode) {
                System.out.println("Клиент запущен в console mode. Сервер: " + host + ":" + port + ".");
                try {
                    new ClientApplication(networkClient).start();
                } finally {
                    networkClient.close();
                }
            } else {
                new GuiClientApplication(networkClient).start();
            }
        } catch (IOException e) {
            System.out.println("Не удалось запустить клиент: " + e.getMessage());
        }
    }

    private static boolean hasFlag(String[] args, String flag) {
        if (args == null) {
            return false;
        }
        for (String arg : args) {
            if (flag.equals(arg)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> positionalArgs(String[] args) {
        List<String> positional = new ArrayList<String>();
        if (args == null) {
            return positional;
        }
        for (String arg : args) {
            if (!arg.startsWith("--")) {
                positional.add(arg);
            }
        }
        return positional;
    }

    private static int parsePort(List<String> positional) {
        if (positional.size() < 2) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(positional.get(1));
        } catch (NumberFormatException e) {
            System.out.println("Некорректный порт, используется " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }
}
