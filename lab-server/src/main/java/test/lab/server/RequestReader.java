package test.lab.server;

import reqres.CommandParams;
import reqres.SerializationUtils;

import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Модуль чтения и десериализации запроса.
 */
public class RequestReader {
    /**
     * Десериализует CommandParams из UDP-датаграммы.
     */
    public CommandParams read(ByteBuffer buffer) throws IOException {
        byte[] data = new byte[buffer.remaining()];
        buffer.get(data);

        try {
            Object object = SerializationUtils.deserialize(data);
            if (!(object instanceof CommandParams)) {
                throw new IOException("Запрос должен быть объектом CommandParams.");
            }
            return (CommandParams) object;
        } catch (ClassNotFoundException e) {
            throw new IOException("Класс запроса неизвестен серверу: " + e.getMessage(), e);
        }
    }
}
