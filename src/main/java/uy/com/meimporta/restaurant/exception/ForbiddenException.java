package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends BadRequestAlertException {
  public ForbiddenException() {
    super(HttpStatus.FORBIDDEN, "Forbidden", "forbidden_messages");
  }
}
