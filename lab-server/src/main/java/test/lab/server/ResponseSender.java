package test.lab.server;

import reqres.CommandResponse;
import reqres.NetworkConstants;
import reqres.ResponseChunk;
import reqres.SerializationUtils;

import java.io.IOException;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.Arrays;
import java.util.UUID;

/**
 * Отвечает только за сериализацию CommandResponse, разбиение ответа на
 * ResponseChunk и отправку этих чанков клиенту.
 */
public class ResponseSender {

    public void send(DatagramChannel channel, SocketAddress clientAddress, CommandResponse response) throws IOException {
        send(channel, clientAddress, UUID.randomUUID().toString(), response);
    }

    public void send(DatagramChannel channel,
                     SocketAddress clientAddress,
                     String responseId,
                     CommandResponse response) throws IOException {
        byte[] responseBytes = SerializationUtils.serialize(response);
        int chunksCount = countChunks(responseBytes.length);

        for (int chunkNumber = 0; chunkNumber < chunksCount; chunkNumber++) {
            int from = chunkNumber * NetworkConstants.RESPONSE_CHUNK_DATA_SIZE;
            int to = Math.min(from + NetworkConstants.RESPONSE_CHUNK_DATA_SIZE, responseBytes.length);
            byte[] chunkData = Arrays.copyOfRange(responseBytes, from, to);

            ResponseChunk chunk = new ResponseChunk(
                    responseId,
                    chunkNumber,
                    chunksCount,
                    chunkData
            );
            byte[] packetData = SerializationUtils.serialize(chunk);
            channel.send(ByteBuffer.wrap(packetData), clientAddress);
        }
    }

    private int countChunks(int bytesCount) {
        return Math.max(1, (bytesCount + NetworkConstants.RESPONSE_CHUNK_DATA_SIZE - 1) / NetworkConstants.RESPONSE_CHUNK_DATA_SIZE);
    }
}
