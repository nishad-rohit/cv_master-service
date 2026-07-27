package org.canivora.exception;

import lombok.Getter;
import org.canivora.enums.Error;

@Getter
public class ConstraintValidationException extends RuntimeException {
    private final String code;

    public ConstraintValidationException(String message) {
        super(message);
        this.code = Error.ERROR_INVALID_REQ.getCode();
    }
}
