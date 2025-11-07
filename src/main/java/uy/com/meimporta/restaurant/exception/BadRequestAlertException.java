package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class BadRequestAlertException extends ErrorResponseException {

  private final String errorKey;

  public BadRequestAlertException(HttpStatus status, String defaultMessage, String errorKey) {
    super(status, getProblemDetail(status, defaultMessage, errorKey), null);
    this.errorKey = errorKey;
  }

  private static ProblemDetail getProblemDetail(
      HttpStatus status, String message, String errorKey) {
    ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, message);
    detail.setProperty("message", "error." + errorKey);
    return detail;
  }

  public String getErrorKey() {
    return errorKey;
  }
}
