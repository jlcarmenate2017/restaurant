package uy.com.meimporta.restaurant.tenant.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import uy.com.meimporta.restaurant.common.dto.BaseDTO;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ChainDTO extends BaseDTO {
  private String fantasyName;
  private String socialReason;
  private String rut;
  private String image;
  private String systemId;
}
