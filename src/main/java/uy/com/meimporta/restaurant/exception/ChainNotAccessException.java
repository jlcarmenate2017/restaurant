package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class ChainNotAccessException extends BadRequestAlertException {
  public ChainNotAccessException() {
    super(
        HttpStatus.BAD_REQUEST,
        "You do not have permission to enter this central house",
        "chain_not_access_exception");
  }
}
