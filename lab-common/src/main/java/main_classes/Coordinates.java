package main_classes;

import java.io.Serializable;

/**
 * Координаты дракона.
 */
public class Coordinates implements Serializable {
    private static final long serialVersionUID = 1L;

    private Double x; // Максимальное значение поля: 155, Поле не может быть null
    private Integer y; // Поле не может быть null

    private Coordinates(Double x, Integer y) {
        this.x = x;
        this.y = y;
    }

    /**
     * @return билдер Coordinates
     */
    public static CoordinatesBuilder builder() {
        return new CoordinatesBuilder();
    }

    public Double getX() {
        return x;
    }

    public Integer getY() {
        return y;
    }

    @Override
    public String toString() {
        return "x: " + x + ", y: " + y;
    }

    /**
     * Билдер для Coordinates.
     */
    public static class CoordinatesBuilder {
        private Double x;
        private Integer y;

        public CoordinatesBuilder x(Double x) {
            this.x = x;
            return this;
        }

        public CoordinatesBuilder y(Integer y) {
            this.y = y;
            return this;
        }

        public Coordinates build() {
            return new Coordinates(x, y);
        }
    }
}
