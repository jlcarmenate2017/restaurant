package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class InvalidUserException extends BadRequestAlertException {
  public InvalidUserException() {
    super(HttpStatus.BAD_REQUEST, "Invalid User Exception", "invalid_user_exception");
  }

  public InvalidUserException(String message) {
    super(HttpStatus.BAD_REQUEST, message, "invalid_user_exception");
  }
}
