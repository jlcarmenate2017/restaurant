package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class InvalidNewPasswordException extends BadRequestAlertException {
  public InvalidNewPasswordException() {
    super(
        HttpStatus.BAD_REQUEST,
        "New password must be different from the last three chosen ones",
        "invalid_new_password");
  }

  public InvalidNewPasswordException(String customMessage) {
    super(HttpStatus.BAD_REQUEST, customMessage, "invalid_new_password");
  }
}
