package main_classes;

import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * Класс, все объекты которого находятся в коллекции драконов.
 */
public class Dragon implements Comparable<Dragon>, Serializable {
    private static final long serialVersionUID = 2L;

    private Long id; // Поле не может быть null, >0, уникально, генерируется средствами БД
    private String name; // Поле не может быть null, Строка не может быть пустой
    private Coordinates coordinates; // Поле не может быть null
    private ZonedDateTime creationDate; // Поле не может быть null, генерируется автоматически
    private int age; // Значение поля должно быть больше 0
    private String description; // Поле может быть null
    private long weight; // Значение поля должно быть больше 0
    private DragonCharacter character; // Поле не может быть null
    private Person killer; // Поле может быть null
    private String ownerLogin; // Логин пользователя, создавшего объект

    private Dragon(Long id,
                   String name,
                   Coordinates coordinates,
                   ZonedDateTime creationDate,
                   int age,
                   String description,
                   long weight,
                   DragonCharacter character,
                   Person killer,
                   String ownerLogin) {
        this.id = id;
        this.name = name;
        this.coordinates = coordinates;
        this.creationDate = creationDate;
        this.age = age;
        this.description = description;
        this.weight = weight;
        this.character = character;
        this.killer = killer;
        this.ownerLogin = ownerLogin;
    }

    /**
     * @return билдер для Dragon
     */
    public static DragonBuilder builder() {
        return new DragonBuilder();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public ZonedDateTime getCreationDate() {
        return creationDate;
    }

    public int getAge() {
        return age;
    }

    public String getDescription() {
        return description;
    }

    public long getWeight() {
        return weight;
    }

    public DragonCharacter getCharacter() {
        return character;
    }

    public Person getKiller() {
        return killer;
    }

    public String getOwnerLogin() {
        return ownerLogin;
    }

    /**
     * Устанавливает id, сгенерированный sequence в базе данных.
     *
     * @param id новый id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Устанавливает дату создания.
     *
     * @param creationDate дата создания
     */
    public void setCreationDate(ZonedDateTime creationDate) {
        this.creationDate = creationDate;
    }

    /**
     * Устанавливает владельца объекта.
     *
     * @param ownerLogin логин владельца
     */
    public void setOwnerLogin(String ownerLogin) {
        this.ownerLogin = ownerLogin;
    }

    @Override
    public String toString() {
        return String.format(
                "id: %s\n"
                        + "owner: %s\n"
                        + "name: %s\n"
                        + "coordinates: %s\n"
                        + "creationDate: %s\n"
                        + "age: %d\n"
                        + "description: %s\n"
                        + "weight: %d\n"
                        + "character: %s\n"
                        + "killer:\n%s\n",
                id,
                ownerLogin == null ? "unknown" : ownerLogin,
                name,
                coordinates,
                creationDate,
                age,
                description == null ? "null" : description,
                weight,
                character,
                killer == null ? "null" : killer.toString()
        );
    }

    /**
     * @return JSON-представление Dragon (с отступами, без внешней запятой)
     */
    public String toJson() {
        StringBuilder json = new StringBuilder("\n  {\n");
        json.append("  \"id\": ").append(id).append(",\n");
        json.append("  \"owner\": ").append(ownerLogin == null ? "null" : "\"" + escape(ownerLogin) + "\"").append(",\n");
        json.append("  \"name\": \"").append(escape(name)).append("\",\n");

        json.append("  \"coordinates\": {\n");
        json.append("    \"x\": ").append(coordinates.getX()).append(",\n");
        json.append("    \"y\": ").append(coordinates.getY()).append("\n");
        json.append("  },\n");

        json.append("  \"creationDate\": \"").append(creationDate.toString()).append("\",\n");
        json.append("  \"age\": ").append(age).append(",\n");
        json.append("  \"description\": ").append(description == null ? "null" : "\"" + escape(description) + "\"").append(",\n");
        json.append("  \"weight\": ").append(weight).append(",\n");
        json.append("  \"character\": \"").append(character).append("\",\n");

        json.append("  \"killer\": ");
        if (killer == null) {
            json.append("null\n");
        } else {
            json.append(killer.toJson()).append("\n");
        }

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

    /**
     * Сравнение по умолчанию (используется при сортировке коллекции перед отправкой клиенту).
     * <p></p>
     * Сравниваем по age, затем по weight, затем по name, затем по id.
     */
    @Override
    public int compareTo(Dragon that) {
        if (that == null) {
            return 1;
        }

        int c = Integer.compare(this.age, that.age);
        if (c != 0) {
            return c;
        }

        c = Long.compare(this.weight, that.weight);
        if (c != 0) {
            return c;
        }

        String n1 = this.name == null ? "" : this.name;
        String n2 = that.name == null ? "" : that.name;
        c = n1.compareToIgnoreCase(n2);
        if (c != 0) {
            return c;
        }

        long id1 = this.id == null ? Long.MIN_VALUE : this.id;
        long id2 = that.id == null ? Long.MIN_VALUE : that.id;
        return Long.compare(id1, id2);
    }

    /**
     * Равенство по id (id уникален).
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Dragon that = (Dragon) obj;
        if (this.id == null || that.id == null) {
            return false;
        }
        return this.id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return (id == null) ? 0 : id.hashCode();
    }

    /**
     * Билдер для Dragon.
     */
    public static class DragonBuilder {
        private Long id;
        private String name;
        private Coordinates coordinates;
        private ZonedDateTime creationDate;
        private int age;
        private String description;
        private long weight;
        private DragonCharacter character;
        private Person killer;
        private String ownerLogin;

        public DragonBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public DragonBuilder name(String name) {
            this.name = name;
            return this;
        }

        public DragonBuilder coordinates(Coordinates coordinates) {
            this.coordinates = coordinates;
            return this;
        }

        public DragonBuilder creationDate(ZonedDateTime creationDate) {
            this.creationDate = creationDate;
            return this;
        }

        public DragonBuilder age(int age) {
            this.age = age;
            return this;
        }

        public DragonBuilder description(String description) {
            this.description = description;
            return this;
        }

        public DragonBuilder weight(long weight) {
            this.weight = weight;
            return this;
        }

        public DragonBuilder character(DragonCharacter character) {
            this.character = character;
            return this;
        }

        public DragonBuilder killer(Person killer) {
            this.killer = killer;
            return this;
        }

        public DragonBuilder ownerLogin(String ownerLogin) {
            this.ownerLogin = ownerLogin;
            return this;
        }

        public Dragon build() {
            return new Dragon(id, name, coordinates, creationDate, age, description, weight, character, killer, ownerLogin);
        }
    }
}
