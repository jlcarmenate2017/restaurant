package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class TerminalNotFoundException extends BadRequestAlertException {
  public TerminalNotFoundException() {
    super(HttpStatus.NOT_FOUND, "Terminal not found", "terminal_not_found_exception");
  }
}
