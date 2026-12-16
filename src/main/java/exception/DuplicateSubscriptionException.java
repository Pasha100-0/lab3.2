package exception;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
public class DuplicateSubscriptionException extends Exception {
    private final String errorCode = "DUPLICATE_SUBSCRIPTION";

    public DuplicateSubscriptionException(String message) {
        super(message);
    }
}
