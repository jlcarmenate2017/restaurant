package uy.com.meimporta.restaurant.tenant.entities.admin;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import uy.com.meimporta.restaurant.common.entities.BaseEntity;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "admin_terminal")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Terminal extends BaseEntity {
  private String name;
  @Column(name = "terminal_code")
  private String terminalCode;
  @Column(name = "pos_id")
  private String posId;
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "store_id", nullable = false)
  @ToString.Exclude
  private Store store;
}