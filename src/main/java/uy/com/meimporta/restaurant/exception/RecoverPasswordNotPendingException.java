package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class RecoverPasswordNotPendingException extends BadRequestAlertException {
  public RecoverPasswordNotPendingException() {
    super(
        HttpStatus.BAD_REQUEST,
        "RECOVER PASSWORD IS NOT PENDING EXCEPTION",
        "recover_password_not_pending_exception");
  }
}
