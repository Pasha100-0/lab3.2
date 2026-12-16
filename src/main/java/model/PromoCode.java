package model;

import exception.InvalidPromoCodeException;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@ToString
public class PromoCode {
    private final String code;
    private final double discountPercent;
    private final LocalDate expirationDate;

    @Builder
    public PromoCode(String code, double discountPercent, LocalDate expirationDate) {
        if (code == null || code.isBlank() || code.contains(" ")) {
            throw new InvalidPromoCodeException("Некорректный промокод: пустой или содержит пробелы!");
        }
        if (!"student13".equalsIgnoreCase(code)) {
            throw new InvalidPromoCodeException("Неверный промокод");
        }
        if (!Double.isFinite(discountPercent) || discountPercent <= 0 || discountPercent > 100) {
            throw new InvalidPromoCodeException("Некорректная скидка: " + discountPercent);
        }
        this.code = code;
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }

    public boolean isExpired() {
        return expirationDate != null && expirationDate.isBefore(LocalDate.now());
    }

    public double apply(double price) {
        return price * (1.0 - discountPercent / 100.0);
    }
}
