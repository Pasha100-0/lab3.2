package exception;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
public class InvalidSubscriptionException extends RuntimeException {
    private final String errorCode = "INVALID_SUBSCRIPTION";

    public InvalidSubscriptionException(String message) {
        super(message);
    }
}
