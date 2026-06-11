package test.lab.server;

import reader_manager.CommandManager;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.DatabaseManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.channels.DatagramChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

/**
 * Многопоточное серверное приложение UDP.
 */
public class ServerApplication {
    private final int port;
    private final CommandManager commandManager;
    private final RequestReceiver requestReceiver = new RequestReceiver();
    private final RequestReader requestReader = new RequestReader();
    private final CommandProcessor commandProcessor;
    private final ResponseSender responseSender = new ResponseSender();
    private final ForkJoinPool requestReadingPool = new ForkJoinPool();
    private final ForkJoinPool responseSendingPool = new ForkJoinPool();
    private boolean running = true;

    public ServerApplication(int port, CommandManager commandManager, DatabaseManager databaseManager) {
        this.port = port;
        this.commandManager = commandManager;
        this.commandProcessor = new CommandProcessor(commandManager, databaseManager);
    }

    public void start() throws IOException {
        try (DatagramChannel channel = DatagramChannel.open();
             Selector selector = Selector.open();
             BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            channel.configureBlocking(false);
            channel.bind(new InetSocketAddress(port));
            channel.register(selector, SelectionKey.OP_READ);

            System.out.println("Сервер запущен на UDP-порту " + port + ". Серверная команда: exit.");

            while (running) {
                processServerConsole(console);
                selector.select(100);

                Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
                while (iterator.hasNext()) {
                    SelectionKey key = iterator.next();
                    iterator.remove();

                    if (key.isReadable()) {
                        processNetworkRequest(channel);
                    }
                }
            }
        } finally {
            shutdownPools();
            System.out.println(commandManager.saveCollection());
            System.out.println("Сервер завершён.");
        }
    }

    private void processServerConsole(BufferedReader console) throws IOException {
        if (!console.ready()) {
            return;
        }

        String command = console.readLine();
        if (command == null) {
            return;
        }

        String normalized = command.trim();
        if ("exit".equals(normalized)) {
            running = false;
        } else if (!normalized.isEmpty()) {
            System.out.println("Серверная команда: exit. Коллекция сохраняется сразу в PostgreSQL.");
        }
    }

    private void processNetworkRequest(final DatagramChannel channel) throws IOException {
        final ReceivedRequest request = requestReceiver.receive(channel);
        if (request == null) {
            return;
        }

        requestReadingPool.execute(new Runnable() {
            @Override
            public void run() {
                readRequestInPool(channel, request);
            }
        });
    }

    private void readRequestInPool(final DatagramChannel channel, final ReceivedRequest request) {
        try {
            final CommandParams params = requestReader.read(request.getBuffer());
            final String responseId = params.getRequestId();
            new Thread(new Runnable() {
                @Override
                public void run() {
                    CommandResponse response = commandProcessor.process(params);
                    sendResponseInPool(channel, request, responseId, response);
                }
            }).start();
        } catch (IOException e) {
            sendResponseInPool(channel, request, null, CommandResponse.error("Ошибка чтения запроса: " + e.getMessage()));
        }
    }

    private void sendResponseInPool(final DatagramChannel channel,
                                    final ReceivedRequest request,
                                    final String responseId,
                                    final CommandResponse response) {
        responseSendingPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    synchronized (channel) {
                        if (responseId == null) {
                            responseSender.send(channel, request.getClientAddress(), response);
                        } else {
                            responseSender.send(channel, request.getClientAddress(), responseId, response);
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Ошибка отправки ответа: " + e.getMessage());
                }
            }
        });
    }

    private void shutdownPools() {
        requestReadingPool.shutdown();
        responseSendingPool.shutdown();
        try {
            requestReadingPool.awaitTermination(2, TimeUnit.SECONDS);
            responseSendingPool.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
