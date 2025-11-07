package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class UserWithoutPermissionsException extends BadRequestAlertException {
  public UserWithoutPermissionsException() {
    super(HttpStatus.FORBIDDEN, "User Without Permission", "user_without_permission_exception");
  }
}
