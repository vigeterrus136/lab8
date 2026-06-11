package test.lab.server;

import java.net.SocketAddress;
import java.nio.ByteBuffer;

public class ReceivedRequest {
    private final SocketAddress clientAddress;
    private final ByteBuffer buffer;

    public ReceivedRequest(SocketAddress clientAddress, ByteBuffer buffer) {
        this.clientAddress = clientAddress;
        this.buffer = buffer;
    }

    public SocketAddress getClientAddress() {
        return clientAddress;
    }

    public ByteBuffer getBuffer() {
        return buffer;
    }
}
