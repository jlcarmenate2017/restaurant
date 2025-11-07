package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class UserAlreadyLoggedInException extends BadRequestAlertException {
  public UserAlreadyLoggedInException() {
    super(HttpStatus.CONFLICT, "User Already LoggedIn", "user_already_logged_in_exception");
  }
}
