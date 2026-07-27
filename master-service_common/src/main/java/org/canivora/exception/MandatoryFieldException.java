package org.canivora.exception;


import org.canivora.enums.Error;

public class MandatoryFieldException extends RuntimeException{
  private final String code;

  public MandatoryFieldException()
  {
    super(Error.ERROR_INVALID_REQ.getDescription());
    this.code = Error.ERROR_INVALID_REQ.getCode();
  }

  public MandatoryFieldException(String message) {
    super(message);

    this.code = Error.ERROR_INVALID_REQ.getCode();
  }

  public String getCode() {
    return code;
  }
}
