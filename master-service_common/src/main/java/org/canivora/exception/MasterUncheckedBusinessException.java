package org.canivora.exception;

import lombok.Getter;

@Getter
public class MasterUncheckedBusinessException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final String code;

	public MasterUncheckedBusinessException(String message, Throwable cause, String code) {
		super(message, cause);
		this.code = code;
	}
	
	public MasterUncheckedBusinessException(String message, String code) {
		super(message);
		this.code = code;
	}

}
