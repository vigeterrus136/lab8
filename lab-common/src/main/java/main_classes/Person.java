package main_classes;

import java.io.Serializable;
import java.util.Objects;

/**
 * Person (killer).
 */
public class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name; // Поле не может быть null, Строка не может быть пустой
    private int height; // Значение поля должно быть больше 0
    private Color eyeColor; // Поле может быть null

    private Person(String name, int height, Color eyeColor) {
        this.name = name;
        this.height = height;
        this.eyeColor = eyeColor;
    }

    /**
     * @return билдер Person
     */
    public static PersonBuilder builder() {
        return new PersonBuilder();
    }

    public String getName() {
        return name;
    }

    public int getHeight() {
        return height;
    }

    public Color getEyeColor() {
        return eyeColor;
    }

    @Override
    public String toString() {
        return String.format(
                "name: %s\nheight: %d\neyeColor: %s\n",
                name,
                height,
                eyeColor == null ? "null" : eyeColor.toString()
        );
    }

    /**
     * @return JSON-представление Person (с отступами)
     */
    public String toJson() {
        StringBuilder json = new StringBuilder("{\n");
        json.append("    \"name\": \"").append(escape(name)).append("\",\n");
        json.append("    \"height\": ").append(height).append(",\n");
        json.append("    \"eyeColor\": ").append(eyeColor == null ? "null" : "\"" + eyeColor + "\"").append("\n");
        json.append("  }");
        return json.toString();
    }

    private static String escape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Person person = (Person) obj;
        return height == person.height
                && Objects.equals(name, person.name)
                && eyeColor == person.eyeColor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, height, eyeColor);
    }

    /**
     * Билдер для Person.
     */
    public static class PersonBuilder {
        private String name;
        private int height;
        private Color eyeColor;

        public PersonBuilder name(String name) {
            this.name = name;
            return this;
        }

        public PersonBuilder height(int height) {
            this.height = height;
            return this;
        }

        public PersonBuilder eyeColor(Color eyeColor) {
            this.eyeColor = eyeColor;
            return this;
        }

        public Person build() {
            return new Person(name, height, eyeColor);
        }
    }
}
