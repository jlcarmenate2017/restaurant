package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends BadRequestAlertException {
  public UnauthorizedException() {
    super(HttpStatus.UNAUTHORIZED, "Unauthorized", "unauthorized_exception");
  }
}
