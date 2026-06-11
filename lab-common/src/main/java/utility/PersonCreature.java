package utility;

import exceptions.InvalidInputException;
import main_classes.Color;
import main_classes.Person;
import main_classes.Person.PersonBuilder;
import reader_manager.InputSource;

import java.io.IOException;

/**
 * Класс для инициализации объекта {@link Person}.
 */
public class PersonCreature {

    /**
     * @param inputSource источник ввода
     * @return возвращает инициализированный пользователем Person
     * @exception InvalidInputException если поле, введённое пользователем, не валидно
     * @exception IOException если произошла ошибка ввода
     */
    public static Person createPerson(InputSource inputSource) throws IOException {
        PersonBuilder person = Person.builder();
        boolean flag = true;

        String consoleRead;
        do {
            try {
                System.out.print("Введите имя killer: ");
                consoleRead = readValue(inputSource);
                if (consoleRead == null || consoleRead.isEmpty()) {
                    throw new InvalidInputException("Поле name должно быть отличным от null и пустой строки!");
                }

                person.name(consoleRead);
                flag = false;
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
        } while (flag);

        flag = true;
        do {
            try {
                System.out.print("Введите рост (height > 0): ");
                consoleRead = readValue(inputSource);
                int height = Integer.parseInt(consoleRead);
                if (height <= 0) {
                    throw new InvalidInputException("height должен быть > 0");
                }

                person.height(height);
                flag = false;
            } catch (NumberFormatException | InvalidInputException e) {
                System.out.println("height должно быть положительным целым числом и не может быть null!");
            }
        } while (flag);

        flag = true;
        do {
            try {
                System.out.print("Введите eyeColor (");
                for (Color c : Color.values()) {
                    System.out.print(c + " ");
                }
                System.out.print(") или пустую строку для null: ");

                consoleRead = readValue(inputSource);
                if (consoleRead == null || consoleRead.isEmpty()) {
                    person.eyeColor(null);
                    flag = false;
                } else {
                    person.eyeColor(Color.valueOf(consoleRead));
                    flag = false;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Такого значения eyeColor нет!");
            }
        } while (flag);

        System.out.println("Создание killer завершено!");
        return person.build();
    }

    private static String readValue(InputSource inputSource) throws IOException {
        String value = inputSource.readLine();
        if (value == null) {
            throw new InvalidInputException("Недостаточно данных для создания объекта Person.");
        }
        return value;
    }
}