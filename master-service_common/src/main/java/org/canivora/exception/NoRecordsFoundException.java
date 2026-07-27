package org.canivora.exception;

import lombok.Getter;
import org.canivora.enums.Error;

@Getter
public class NoRecordsFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	private final String code;

	public NoRecordsFoundException() {
		super(Error.ERROR_NO_RECORD.getDescription());
		this.code = Error.ERROR_NO_RECORD.getCode();
	}

}