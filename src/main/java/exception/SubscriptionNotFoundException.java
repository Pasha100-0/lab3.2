package exception;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
public class SubscriptionNotFoundException extends Exception {
    private final String errorCode = "SUBSCRIPTION_NOT_FOUND";

    public SubscriptionNotFoundException(String message) {
        super(message);
    }
}
