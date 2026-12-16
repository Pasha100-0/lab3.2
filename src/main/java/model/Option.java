package model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class Option {
    private final String name;
    private final double price;

    @Builder
    public Option(String name, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя опции не может быть пустым!");
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Цена опции должна быть конечной и неотрицательной!");
        }
        this.name = name;
        this.price = price;
    }
}
