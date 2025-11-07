package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class CustomCredencialsExpiredException extends BadRequestAlertException {
  public CustomCredencialsExpiredException() {
    super(
        HttpStatus.NOT_ACCEPTABLE,
        "User credentials have expired",
        "user_credentials_have_expired");
  }
}
