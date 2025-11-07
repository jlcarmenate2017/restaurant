package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class BlockedUserException extends BadRequestAlertException {
  public BlockedUserException() {
    super(HttpStatus.BAD_REQUEST, "Blocked User Exception", "blocked_user_exception");
  }
}
