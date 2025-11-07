package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class MissingResourceException extends BadRequestAlertException {
  public MissingResourceException() {
    super(HttpStatus.BAD_REQUEST, "MISSING RESOURCE EXCEPTION", "missing_resource_exception");
  }

  public MissingResourceException(String message) {
    super(HttpStatus.BAD_REQUEST, message, "missing_resource_exception");
  }
}
