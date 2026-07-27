package org.canivora.exception;

public class MasterCheckedBusinessException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final String code;

	public MasterCheckedBusinessException(String message, Throwable cause, String code) {
		super(message, cause);
		this.code = code;
	}
	
	public MasterCheckedBusinessException(String message, String code) {
		super(message);
		this.code = code;
	}

	public String getCode() {
		return code;
	}
}