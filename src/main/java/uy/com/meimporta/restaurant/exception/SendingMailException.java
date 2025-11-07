package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class SendingMailException extends BadRequestAlertException {
  public SendingMailException() {
    super(HttpStatus.BAD_REQUEST, "ERROR SENDING MAIL", "error_sending_mail_exception");
  }
}
