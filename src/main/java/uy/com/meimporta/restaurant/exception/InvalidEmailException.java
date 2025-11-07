package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class InvalidEmailException extends BadRequestAlertException {
  public InvalidEmailException() {
    super(HttpStatus.BAD_REQUEST, "INVALID EMAIL EXCEPTION", "invalid_email_exception");
  }
}
