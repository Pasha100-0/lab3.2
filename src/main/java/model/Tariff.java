package model;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public enum Tariff {
    BASIC(0.90),
    STANDARD(1.00),
    PREMIUM(1.50);

    private final double priceMultiplier;

    Tariff(double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }
}
