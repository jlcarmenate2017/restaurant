package uy.com.meimporta.restaurant.exception;

import org.springframework.http.HttpStatus;

public class DeviceNotFoundException extends BadRequestAlertException {
  public DeviceNotFoundException() {
    super(HttpStatus.BAD_REQUEST, "Device not found Exception", "device_not_found_exception");
  }

  public DeviceNotFoundException(String message) {
    super(HttpStatus.NOT_FOUND, message, "device_not_found_exception");
  }
}
