package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class TerminalSelectedException extends BadRequestAlertException {
  public TerminalSelectedException(String message) {
    super(HttpStatus.BAD_REQUEST, message, "terminal_selected_exception");
  }
}
