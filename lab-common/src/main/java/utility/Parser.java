package utility;

import exceptions.JsonParseException;
import main_classes.Color;
import main_classes.Coordinates;
import main_classes.Dragon;
import main_classes.DragonCharacter;
import main_classes.Person;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Парсер коллекции из/в JSON.
 *
 * @see commands.Save
 */
public class Parser {

    private Parser() {
    }

    /**
     * Сериализация коллекции в JSON.
     *
     * @param fileName путь до файла
     * @param collectionManager менеджер коллекции
     * @return сообщение о результате сохранения
     */
    public static String toJson(String fileName, CollectionManager collectionManager) {
        String json = collectionManager.getSorted().stream()
                .map(Dragon::toJson)
                .collect(Collectors.joining(",", "[", "\n]"));

        try (FileWriter writer = new FileWriter(fileName, false)) {
            writer.write(json);
            return "Коллекция записана в json";
        } catch (IOException e) {
            return "Ошибка при записи в файл: " + e.getMessage();
        }
    }

    /**
     * Десериализация коллекции из JSON.
     *
     * @param fileName путь до файла
     * @param collectionManager менеджер коллекции
     */
    public static void fromJson(String fileName, CollectionManager collectionManager) {
        File file = new File(fileName);

        if (!file.exists()) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("[\n]");
            } catch (IOException e) {
                System.out.println("Ошибка: файл не существует и не удалось создать новый: " + e.getMessage());
                System.exit(0);
            }
        } else if (file.length() == 0) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("[\n]");
            } catch (IOException e) {
                System.out.println("Ошибка при записи в пустой файл: " + e.getMessage());
            }
        }

        StringBuilder text = new StringBuilder();
        try (InputStreamReader isr = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
             BufferedReader reader = new BufferedReader(isr)) {

            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append('\n');
            }
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
            System.out.println("Раздайте права!");
            System.exit(0);
            return;
        }

        String jsonText = text.toString().trim();
        if (jsonText.isEmpty()) {
            return;
        }

        Object root;
        try {
            root = Json.parse(jsonText);
        } catch (JsonParseException e) {
            System.out.println("Некорректный JSON: " + e.getMessage());
            System.out.println("Коллекция будет считаться пустой.");
            return;
        }

        if (!(root instanceof List)) {
            System.out.println("Ошибка: корневой элемент JSON должен быть массивом.");
            return;
        }

        List<?> arr = (List<?>) root;
        for (Object item : arr) {
            if (!(item instanceof Map)) {
                System.out.println("Пропуск элемента: ожидается JSON-объект.");
                continue;
            }
            try {
                Dragon dragon = mapToDragon((Map<String, Object>) item);
                if (dragon != null) {
                    collectionManager.addLoaded(dragon);
                }
            } catch (RuntimeException e) {
                System.out.println("Пропуск элемента из-за ошибки: " + e.getMessage());
            }
        }
    }

    private static Dragon mapToDragon(Map<String, Object> data) {
        Long id = asLong(data.get("id"));
        String name = asString(data.get("name"));

        Map<String, Object> coords = asMap(data.get("coordinates"));
        Double x = asDouble(coords.get("x"));
        Integer y = asInt(coords.get("y"));
        Coordinates coordinates = Coordinates.builder().x(x).y(y).build();

        String creationStr = asString(data.get("creationDate"));
        ZonedDateTime creationDate = ZonedDateTime.parse(creationStr);

        int age = asInt(data.get("age"));
        String description = asNullableString(data.get("description"));
        long weight = asLong(data.get("weight"));

        String characterStr = asString(data.get("character"));
        DragonCharacter character = DragonCharacter.valueOf(characterStr);

        Person killer = null;
        Object killerObj = data.get("killer");
        if (killerObj != null) {
            Map<String, Object> killerMap = asMap(killerObj);
            String killerName = asString(killerMap.get("name"));
            int killerHeight = asInt(killerMap.get("height"));
            Color eyeColor = null;
            Object eyeObj = killerMap.get("eyeColor");
            if (eyeObj != null) {
                String eyeStr = asString(eyeObj);
                if (!"null".equals(eyeStr)) {
                    eyeColor = Color.valueOf(eyeStr);
                }
            }
            killer = Person.builder().name(killerName).height(killerHeight).eyeColor(eyeColor).build();
        }

        return Dragon.builder()
                .id(id)
                .name(name)
                .coordinates(coordinates)
                .creationDate(creationDate)
                .age(age)
                .description(description)
                .weight(weight)
                .character(character)
                .killer(killer)
                .build();
    }

    private static Map<String, Object> asMap(Object object) {
        if (object instanceof Map) {
            return (Map<String, Object>) object;
        }
        throw new IllegalArgumentException("Ожидался объект JSON (Map)");
    }

    private static String asString(Object object) {
        if (object instanceof String) {
            return (String) object;
        }
        if (object == null) {
            throw new IllegalArgumentException("Ожидалась строка, но получен null");
        }
        return String.valueOf(object);
    }

    private static String asNullableString(Object object) {
        if (object == null) {
            return null;
        }
        if (object instanceof String) {
            return (String) object;
        }
        return String.valueOf(object);
    }

    private static Long asLong(Object object) {
        if (object instanceof Long) {
            return (Long) object;
        }
        if (object instanceof Integer) {
            return ((Integer) object).longValue();
        }
        if (object instanceof Double) {
            return ((Double) object).longValue();
        }
        if (object instanceof String) {
            return Long.parseLong((String) object);
        }
        throw new IllegalArgumentException("Ожидалось число (long)");
    }

    private static Integer asInt(Object object) {
        if (object instanceof Integer) {
            return (Integer) object;
        }
        if (object instanceof Long) {
            return ((Long) object).intValue();
        }
        if (object instanceof Double) {
            return ((Double) object).intValue();
        }
        if (object instanceof String) {
            return Integer.parseInt((String) object);
        }
        throw new IllegalArgumentException("Ожидалось число (int)");
    }

    private static Double asDouble(Object object) {
        if (object instanceof Double) {
            return (Double) object;
        }
        if (object instanceof Integer) {
            return ((Integer) object).doubleValue();
        }
        if (object instanceof Long) {
            return ((Long) object).doubleValue();
        }
        if (object instanceof String) {
            return Double.parseDouble((String) object);
        }
        throw new IllegalArgumentException("Ожидалось число (double)");
    }
}