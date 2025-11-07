package uy.com.meimporta.restaurant.tenant.entities.admin;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import uy.com.meimporta.restaurant.common.entities.BaseEntity;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "admin_chain")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Chain extends BaseEntity {
  @Column(name = "fantasy_name", nullable = false)
  private String fantasyName;
  @Column(name = "social_reason", nullable = false)
  private String socialReason;
  @Column(name = "rut", nullable = false)
  private String rut;
  private String image;
  @Column(name = "system_id", nullable = false)
  private String systemId;

  @OneToMany(mappedBy = "chain", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  @ToString.Exclude
  private List<Store> stores = new ArrayList<>();
}