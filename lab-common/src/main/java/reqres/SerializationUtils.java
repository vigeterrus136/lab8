package reqres;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public final class SerializationUtils {
    private SerializationUtils() {
        throw new UnsupportedOperationException("This is an utility class and can not be instantiated");
    }

    /**
     * Сериализует объект в массив байтов для отправки по UDP.
     *
     * @param object сериализуемый объект
     * @return массив байтов
     * @throws IOException если объект не удалось сериализовать
     */
    public static byte[] serialize(Serializable object) throws IOException {
        try (ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
             ObjectOutputStream objectStream = new ObjectOutputStream(byteStream)) {
            objectStream.writeObject(object);
            objectStream.flush();
            return byteStream.toByteArray();
        }
    }

    /**
     * Десериализует объект из массива байтов, полученного по UDP.
     *
     * @param data массив байтов
     * @return объект
     * @throws IOException если данные повреждены
     * @throws ClassNotFoundException если класс объекта неизвестен приложению
     */
    public static Object deserialize(byte[] data) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream byteStream = new ByteArrayInputStream(data);
             ObjectInputStream objectStream = new ObjectInputStream(byteStream)) {
            return objectStream.readObject();
        }
    }
}
