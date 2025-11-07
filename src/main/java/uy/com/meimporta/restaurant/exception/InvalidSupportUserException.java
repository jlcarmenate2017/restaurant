package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class InvalidSupportUserException extends BadRequestAlertException {
  public InvalidSupportUserException() {
    super(
        HttpStatus.BAD_REQUEST, "Invalid Support User Exception", "invalid_support_user_exception");
  }

  public InvalidSupportUserException(String message) {
    super(HttpStatus.BAD_REQUEST, message, "invalid_support_user_exception");
  }
}
