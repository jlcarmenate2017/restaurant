package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class ChainNotFoundException extends BadRequestAlertException {
  public ChainNotFoundException() {
    super(HttpStatus.NOT_FOUND, "Chain not found", "chain_not_found_exception");
  }
}
