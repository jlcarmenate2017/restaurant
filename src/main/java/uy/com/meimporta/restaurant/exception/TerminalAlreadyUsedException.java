package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class TerminalAlreadyUsedException extends BadRequestAlertException {
  public TerminalAlreadyUsedException() {
    super(HttpStatus.BAD_REQUEST, "Terminal Already Used", "terminal_already_used_exception");
  }
}
