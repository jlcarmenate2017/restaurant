package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class StoreNotFoundException extends BadRequestAlertException {
  public StoreNotFoundException() {
    super(HttpStatus.NOT_FOUND, "Store not found", "store_not_found_exception");
  }
}
