package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class TerminalNotOfflineException extends BadRequestAlertException {
  public TerminalNotOfflineException() {
    super(HttpStatus.BAD_REQUEST, "Terminal is not offline", "terminal_not_offline_exception");
  }
}
