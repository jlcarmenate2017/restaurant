package uy.com.meimporta.restaurant.tenant.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import uy.com.meimporta.restaurant.common.dto.BaseDTO;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TerminalDTO extends BaseDTO {
  private String name;
  private String terminalCode;
  private String posId;
  private Long storeId;
  private String storeName;
}