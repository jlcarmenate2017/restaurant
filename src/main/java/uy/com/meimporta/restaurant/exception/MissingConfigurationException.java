package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class MissingConfigurationException extends BadRequestAlertException {
  public MissingConfigurationException() {
    super(
        HttpStatus.BAD_REQUEST,
        "MISSING CONFIGURATION EXCEPTION",
        "missing_configuration_exception");
  }

  public MissingConfigurationException(String message) {
    super(HttpStatus.BAD_REQUEST, message, "missing_configuration_exception");
  }
}
