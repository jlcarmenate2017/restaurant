package uy.com.meimporta.restaurant.tenant.entities.admin;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "admin_store")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Store extends BaseEntity {
  @Column(name = "name", nullable = false)
  private String name;
  private String email;
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "chain_id", nullable = false)
  @ToString.Exclude
  private Chain chain;

  @OneToMany(mappedBy = "store", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private Set<Terminal> terminals = new HashSet<>();

  @OneToMany(mappedBy = "store", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private Set<StoreTable> tables = new HashSet<>();
}