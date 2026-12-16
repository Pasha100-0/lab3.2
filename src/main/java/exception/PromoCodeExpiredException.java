package exception;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
public class PromoCodeExpiredException extends Exception {
    private final String errorCode = "PROMO_CODE_EXPIRED";

    public PromoCodeExpiredException(String message) {
        super(message);
    }
}
