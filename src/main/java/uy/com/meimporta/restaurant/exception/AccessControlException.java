package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class AccessControlException extends BadRequestAlertException {
  public AccessControlException() {
    super(
        HttpStatus.BAD_REQUEST,
        "Please, verify your access data, it is not "
            + "possible to access with the combination Central House - Local - Terminal",
        "access_control_exception");
  }
}
