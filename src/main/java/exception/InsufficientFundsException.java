package exception;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
public class InsufficientFundsException extends Exception {
    private final String errorCode = "INSUFFICIENT_FUNDS";

    public InsufficientFundsException(String message) {
        super(message);
    }
}
