package org.canivora.exception;


import lombok.Getter;
import org.canivora.enums.Error;
@Getter
public class DuplicatePostRecordException extends RuntimeException {

    private final String code;

    public DuplicatePostRecordException() {
        super(Error.ERROR_DUPLICATE_REQUEST.getDescription());
        this.code = Error.ERROR_DUPLICATE_REQUEST.getCode();
    }

}