package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class InvalidPinException extends BadRequestAlertException {
  public InvalidPinException() {
    super(HttpStatus.BAD_REQUEST, "Invalid Pin Exception", "invalid_pin_exception");
  }
}
