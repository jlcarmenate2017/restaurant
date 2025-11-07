package uy.com.meimporta.restaurant.config;

import lombok.Data;

@Data
public class PlatformData {
  private String secret;
  private int expiration;
  private int expirationOrder;
  private int refreshExpiration;
}
