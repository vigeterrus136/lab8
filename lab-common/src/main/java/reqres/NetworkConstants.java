package reqres;

/**
 * Общие сетевые настройки протокола обмена клиента и сервера.
 */
public final class NetworkConstants {
    /**
     * Максимальный размер UDP-пакета без IP-фрагментации на уровне Java DatagramPacket.
     */
    public static final int MAX_UDP_PACKET_SIZE = 65507;

    /**
     * Размер полезной нагрузки одного ResponseChunk.
     *
     * <p>Он меньше максимального размера UDP-пакета, потому что сам ResponseChunk
     * тоже сериализуется и добавляет служебные байты.</p>
     */
    public static final int RESPONSE_CHUNK_DATA_SIZE = 60000;


    public static final int CLIENT_TIMEOUT_MILLIS = 4000;

    /**
     * Пауза перед повторной отправкой запроса.
     */
    public static final int RECONNECT_PAUSE_MILLIS = 1000;

    private NetworkConstants() {
    }
}
