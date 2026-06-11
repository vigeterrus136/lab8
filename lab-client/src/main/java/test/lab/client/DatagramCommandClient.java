package test.lab.client;

import reqres.CommandParams;
import reqres.CommandResponse;
import reqres.NetworkConstants;
import reqres.ResponseChunk;
import reqres.SerializationUtils;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.Arrays;

/**
 * Клиентский сетевой модуль на UDP-датаграммах.
 */
public class DatagramCommandClient implements Closeable {
    private static final int MAX_ATTEMPTS = 3;

    private final InetAddress host;
    private final int port;
    private DatagramSocket socket;

    public DatagramCommandClient(String host, int port) throws IOException {
        this.host = InetAddress.getByName(host);
        this.port = port;
        reconnect();
    }

    /**
     * Отправляет сериализованный объект команды и ожидает CommandResponse,
     * собранный из ResponseChunk.
     */
    public CommandResponse send(CommandParams params) throws IOException {
        CommandParams request = ensureRequestId(params);
        byte[] requestData = SerializationUtils.serialize(request);
        SocketTimeoutException lastTimeout = null;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                sendRequest(requestData);
                byte[] responseBytes = receiveResponseBytes(request.getRequestId());
                return deserializeResponse(responseBytes);
            } catch (SocketTimeoutException e) {
                lastTimeout = e;
                if (attempt < MAX_ATTEMPTS) {
                    reconnectAfterDisconnect();
                }
            }
        }

        throw new SocketTimeoutException("Сервер не ответил после " + MAX_ATTEMPTS
                + " попыток. Проверьте host/port, запущен ли сервер и доступен ли UDP.");
    }

    @Override
    public void close() {
        if (socket != null) {
            socket.close();
        }
    }

    private CommandParams ensureRequestId(CommandParams params) {
        if (params.hasRequestId()) {
            return params;
        }
        return params.toBuilder().build();
    }

    private void sendRequest(byte[] requestData) throws IOException {
        DatagramPacket requestPacket = new DatagramPacket(requestData, requestData.length, host, port);
        socket.send(requestPacket);
    }

    /**
     * Принимает все ResponseChunk для одного responseId и собирает исходный byte[].
     */
    private byte[] receiveResponseBytes(String responseId) throws IOException {
        byte[][] chunks = null;
        int receivedChunks = 0;

        while (chunks == null || receivedChunks < chunks.length) {
            ResponseChunk chunk = receiveChunk();
            if (!isExpectedChunk(chunk, responseId)) {
                continue;
            }

            if (chunks == null) {
                chunks = new byte[chunk.getChunksCount()][];
            }

            int chunkNumber = chunk.getChunkNumber();
            if (chunks[chunkNumber] == null) {
                chunks[chunkNumber] = chunk.getData();
                receivedChunks++;
            }
        }

        return joinChunks(chunks);
    }

    private ResponseChunk receiveChunk() throws IOException {
        byte[] responseBuffer = new byte[NetworkConstants.MAX_UDP_PACKET_SIZE];
        DatagramPacket responsePacket = new DatagramPacket(responseBuffer, responseBuffer.length);
        socket.receive(responsePacket);

        byte[] responseData = Arrays.copyOf(responsePacket.getData(), responsePacket.getLength());
        try {
            Object object = SerializationUtils.deserialize(responseData);
            if (!(object instanceof ResponseChunk)) {
                throw new IOException("Ответ сервера должен быть объектом ResponseChunk.");
            }
            return (ResponseChunk) object;
        } catch (ClassNotFoundException e) {
            throw new IOException("Класс чанка ответа неизвестен клиенту: " + e.getMessage(), e);
        }
    }

    private boolean isExpectedChunk(ResponseChunk chunk, String responseId) {
        return responseId.equals(chunk.getResponseId())
                && chunk.getChunksCount() > 0
                && chunk.getChunkNumber() >= 0
                && chunk.getChunkNumber() < chunk.getChunksCount();
    }

    private byte[] joinChunks(byte[][] chunks) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (byte[] chunk : chunks) {
            if (chunk == null) {
                throw new IOException("Не все чанки ответа были получены.");
            }
            output.write(chunk);
        }
        return output.toByteArray();
    }

    private CommandResponse deserializeResponse(byte[] responseData) throws IOException {
        try {
            Object object = SerializationUtils.deserialize(responseData);
            if (!(object instanceof CommandResponse)) {
                throw new IOException("Собранный ответ должен быть объектом CommandResponse.");
            }
            return (CommandResponse) object;
        } catch (ClassNotFoundException e) {
            throw new IOException("Класс ответа неизвестен клиенту: " + e.getMessage(), e);
        }
    }

    private void reconnectAfterDisconnect() throws IOException {
        reconnect();
        try {
            Thread.sleep(NetworkConstants.RECONNECT_PAUSE_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Ожидание реконнекта прервано.", e);
        }
    }

    private void reconnect() throws IOException {
        close();
        socket = new DatagramSocket();
        socket.setSoTimeout(NetworkConstants.CLIENT_TIMEOUT_MILLIS);
    }
}
