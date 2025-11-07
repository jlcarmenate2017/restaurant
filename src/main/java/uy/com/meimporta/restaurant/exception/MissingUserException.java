package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class MissingUserException extends BadRequestAlertException {
  public MissingUserException() {
    super(HttpStatus.BAD_REQUEST, "MISSING USER EXCEPTION", "missing_user_exception");
  }

  public MissingUserException(String message) {
    super(HttpStatus.BAD_REQUEST, message, "missing_user_exception");
  }
}
