package test.lab.server;

import java.io.IOException;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;

/**
 * Модуль приёма запросов от клиентов.
 */
public class RequestReceiver {
    private static final int BUFFER_SIZE = 65507;

    /**
     * Принимает один UDP-запрос в неблокирующем режиме.
     */
    public ReceivedRequest receive(DatagramChannel channel) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
        SocketAddress clientAddress = channel.receive(buffer);
        if (clientAddress == null) {
            return null;
        }
        buffer.flip();
        return new ReceivedRequest(clientAddress, buffer);
    }
}
