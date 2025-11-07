package uy.com.meimporta.restaurant.interceptors;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uy.com.meimporta.restaurant.tenant.entities.admin.Terminal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthExpress {
  private String tenantId;
  private String userId;
  private String userName;
  private String supervisorId;
  private String supervisorName;
  private Terminal terminal;
  private TokenRole role;
}
