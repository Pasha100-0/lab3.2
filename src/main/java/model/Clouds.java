package model;

import exception.InvalidSubscriptionException;
import exception.PromoCodeExpiredException;
import lombok.Getter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Getter
@ToString
public abstract class Clouds {
    private static final Pattern EMPTY_PATTERN = Pattern.compile("^\\s*$");

    private final String name;
    private final double basePrice;
    private final int type;
    private final int frequency;
    private final Tariff tariff;
    private final List<Option> appliedOptions = new ArrayList<>();
    private final List<PromoCode> appliedPromos = new ArrayList<>();

    protected Clouds(String name, double basePrice, int type, int frequency, Tariff tariff) {
        if (name == null || EMPTY_PATTERN.matcher(name).matches()) {
            throw new InvalidSubscriptionException("Имя подписки не может быть пустым!");
        }
        if (!Double.isFinite(basePrice) || basePrice <= 0) {
            throw new InvalidSubscriptionException(
                    "Базовая стоимость подписки должна быть больше нуля! Передано: " + basePrice);
        }
        if (frequency <= 0) {
            throw new InvalidSubscriptionException("Частота должна быть больше нуля!");
        }
        if (tariff == null) {
            throw new InvalidSubscriptionException("Тариф подписки не может быть пустым!");
        }
        if (type != 100 && type != 512 && type != 2048) {
            throw new InvalidSubscriptionException("Объём хранилища должен быть 100, 512 или 2048 ГБ!");
        }
        this.name = name;
        this.basePrice = basePrice;
        this.type = type;
        this.frequency = frequency;
        this.tariff = tariff;
    }

    protected Clouds(String name, double basePrice, int type, int frequency) {
        this(name, basePrice, type, frequency, Tariff.STANDARD);
    }

    protected Clouds(String name, double basePrice, int type) {
        this(name, basePrice, type, 1, Tariff.STANDARD);
    }

    public static int getCoeff(int type) {
        return switch (type) {
            case 100 -> 1;
            case 512 -> 2;
            case 2048 -> 4;
            default -> throw new IllegalArgumentException("Неизвестный объём хранилища: " + type);
        };
    }

    public void addOption(Option option) {
        if (option == null) {
            throw new IllegalArgumentException("Нельзя добавить пустую опцию (null)!");
        }
        appliedOptions.add(option);
    }

    public void addPromo(PromoCode promo) throws PromoCodeExpiredException {
        if (promo == null) {
            throw new IllegalArgumentException("Промокод не может быть null!");
        }
        if (promo.isExpired()) {
            throw new PromoCodeExpiredException("Промокод " + promo.getCode() + " истёк!");
        }
        appliedPromos.add(promo);
    }

    protected double optionsCost() {
        return appliedOptions.stream().mapToDouble(Option::getPrice).sum();
    }

    public double calculateBillingPrice() {
        double discountMultiplier = appliedPromos.stream()
                .mapToDouble(promo -> 1.0 - promo.getDiscountPercent() / 100.0)
                .reduce(1.0, (left, right) -> left * right);
        return calculatePrice() * discountMultiplier;
    }

    protected double applyTariff(double baseAmount) {
        return baseAmount * tariff.getPriceMultiplier();
    }

    public abstract double calculatePrice();
}
