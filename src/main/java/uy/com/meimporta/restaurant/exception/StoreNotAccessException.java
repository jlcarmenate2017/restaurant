package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class StoreNotAccessException extends BadRequestAlertException {
  public StoreNotAccessException() {
    super(
        HttpStatus.BAD_REQUEST,
        "You do not have permission to enter this store",
        "store_not_access_exception");
  }
}
