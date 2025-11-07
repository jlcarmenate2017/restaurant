package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends BadRequestAlertException {
  public BadRequestException() {
    super(HttpStatus.BAD_REQUEST, "Bad credentials", "bad_request_exception");
  }
}
