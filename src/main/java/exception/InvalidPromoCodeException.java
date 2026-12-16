package exception;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
public class InvalidPromoCodeException extends RuntimeException {
    private final String errorCode = "INVALID_PROMO_CODE";

    public InvalidPromoCodeException(String message) {
        super(message);
    }
}
