package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class UserWithoutRolesException extends BadRequestAlertException {
  public UserWithoutRolesException() {
    super(HttpStatus.FORBIDDEN, "User Without roles", "user_without_roles_exception");
  }
}
