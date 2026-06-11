package reqres;

import java.io.Serializable;
import java.util.Arrays;

/**
 * Один UDP-фрагмент сериализованного CommandResponse.
 *
 * <p>Сервер всегда отправляет клиенту именно ResponseChunk. Если CommandResponse
 * помещается в один фрагмент, chunksCount равен 1. Если ответ большой, например
 * результат show с большой коллекцией, сервер отправляет несколько ResponseChunk.
 * Клиент собирает data всех чанков обратно в общий byte[] и только потом
 * десериализует CommandResponse.</p>
 */
public class ResponseChunk implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String responseId;
    private final int chunkNumber;
    private final int chunksCount;
    private final byte[] data;

    public ResponseChunk(String responseId, int chunkNumber, int chunksCount, byte[] data) {
        this.responseId = responseId;
        this.chunkNumber = chunkNumber;
        this.chunksCount = chunksCount;
        this.data = Arrays.copyOf(data, data.length);
    }

    public String getResponseId() {
        return responseId;
    }

    public int getChunkNumber() {
        return chunkNumber;
    }

    public int getChunksCount() {
        return chunksCount;
    }

    public byte[] getData() {
        return Arrays.copyOf(data, data.length);
    }
}
