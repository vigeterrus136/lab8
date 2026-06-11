package utility;

import exceptions.InvalidInputException;
import main_classes.Coordinates;
import main_classes.Coordinates.CoordinatesBuilder;
import main_classes.Dragon;
import main_classes.Dragon.DragonBuilder;
import main_classes.DragonCharacter;
import reader_manager.InputSource;

import java.io.IOException;

/**
 * Класс для инициализации объекта {@link Dragon} (используется в CLI при командах add, update, add_if_min, remove_greater).
 */
public class DragonCreature {

    /**
     * @param inputSource источник ввода
     * @return Возвращает созданный пользователем объект Dragon (без auto-полей id/creationDate).
     * @exception InvalidInputException если поле, введённое пользователем, не валидно
     * @exception IOException если произошла ошибка ввода
     */
    public static Dragon createDragon(InputSource inputSource) throws IOException {
        boolean flag = true;
        DragonBuilder dragon = Dragon.builder();
        String consoleRead;

        do {
            try {
                System.out.print("Введите имя дракона: ");
                consoleRead = readValue(inputSource);
                if (consoleRead == null || consoleRead.isEmpty()) {
                    throw new InvalidInputException("Поле name должно быть отличным от null и пустой строки!");
                }

                dragon.name(consoleRead);
                flag = false;
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
        } while (flag);

        CoordinatesBuilder coordinates = Coordinates.builder();
        flag = true;

        Double x;
        do {
            try {
                System.out.print("Введите координату x (<= 155): ");
                consoleRead = readValue(inputSource);
                x = Double.parseDouble(consoleRead);
                if (x > 155) {
                    throw new InvalidInputException("Максимальное значение x: 155");
                }
                coordinates.x(x);
                flag = false;
            } catch (NumberFormatException | InvalidInputException e) {
                System.out.println("Координата x должна быть числом типа Double и <= 155!");
            }
        } while (flag);

        flag = true;

        Integer y;
        do {
            try {
                System.out.print("Введите координату y: ");
                consoleRead = readValue(inputSource);
                y = Integer.parseInt(consoleRead);
                coordinates.y(y);
                flag = false;
            } catch (NumberFormatException e) {
                System.out.println("Координата y должна быть числом типа Integer и не может быть null!");
            }
        } while (flag);

        dragon.coordinates(coordinates.build());

        flag = true;
        do {
            try {
                System.out.print("Введите age (> 0): ");
                consoleRead = readValue(inputSource);
                int age = Integer.parseInt(consoleRead);
                if (age <= 0) {
                    throw new InvalidInputException("age должен быть > 0");
                }
                dragon.age(age);
                flag = false;
            } catch (NumberFormatException | InvalidInputException e) {
                System.out.println("Возраст должен быть положительным целым числом!");
            }
        } while (flag);

        flag = true;
        do {
            try {
                System.out.print("Введите description (или пустую строку для null): ");
                consoleRead = readValue(inputSource);
                if (consoleRead == null || consoleRead.isEmpty()) {
                    dragon.description(null);
                } else {
                    dragon.description(consoleRead);
                }
                flag = false;
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
        } while (flag);

        flag = true;
        do {
            try {
                System.out.print("Введите weight (> 0): ");
                consoleRead = readValue(inputSource);
                long weight = Long.parseLong(consoleRead);
                if (weight <= 0) {
                    throw new InvalidInputException("weight должен быть > 0");
                }
                dragon.weight(weight);
                flag = false;
            } catch (NumberFormatException | InvalidInputException e) {
                System.out.println("weight должен быть положительным числом типа long!");
            }
        } while (flag);

        flag = true;
        do {
            try {
                System.out.print("Введите character (");
                for (DragonCharacter ch : DragonCharacter.values()) {
                    System.out.print(ch + " ");
                }
                System.out.print("): ");
                consoleRead = readValue(inputSource);
                dragon.character(DragonCharacter.valueOf(consoleRead));
                flag = false;
            } catch (IllegalArgumentException e) {
                System.out.println("Такого значения character нет!");
            }
        } while (flag);

        flag = true;
        do {
            try {
                System.out.print("Есть ли killer? (yes/no): ");
                consoleRead = readValue(inputSource);
                if ("yes".equalsIgnoreCase(consoleRead)) {
                    dragon.killer(PersonCreature.createPerson(inputSource));
                    flag = false;
                } else if ("no".equalsIgnoreCase(consoleRead)) {
                    dragon.killer(null);
                    flag = false;
                } else {
                    throw new InvalidInputException("Введите yes или no");
                }
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
        } while (flag);

        System.out.println("Создание Dragon завершено!");
        return dragon.build();
    }

    private static String readValue(InputSource inputSource) throws IOException {
        String value = inputSource.readLine();
        if (value == null) {
            throw new InvalidInputException("Недостаточно данных для создания объекта Dragon.");
        }
        return value;
    }
}