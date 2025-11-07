package uy.com.meimporta.restaurant.configdb.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class Login {
  @NotNull
  private String user;
  @NotNull
  private String password;
  @NotNull
  private boolean force;
}
