package uy.com.meimporta.restaurant.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uy.com.meimporta.restaurant.interceptors.TokenRole;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TenantContext {
  private TokenRole role;
  private String tenantId;
  private String supervisorId;
  private String supervisorName;
  private String userId;
  private String userName;
  private Long terminalId;
  private String terminalName;
  private Long storeId;
  private String storeName;
  private Long chainId;
  private String chainName;
  private Long tableId;
}
