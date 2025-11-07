package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class SameUserException extends BadRequestAlertException {
  public SameUserException() {
    super(HttpStatus.BAD_REQUEST, "Same User Exception", "same_user_exception");
  }
}
