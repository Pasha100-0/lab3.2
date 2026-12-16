package exception;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
public class InvalidEmailException extends RuntimeException {
    private final String errorCode = "INVALID_EMAIL";

    public InvalidEmailException(String message) {
        super(message);
    }
}
