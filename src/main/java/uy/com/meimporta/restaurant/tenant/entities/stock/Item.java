package uy.com.meimporta.restaurant.tenant.entities.stock;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import uy.com.meimporta.restaurant.common.entities.BaseEntity;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "stock_item")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Item extends BaseEntity {
  private String description;
  private BigDecimal price;
  private String imageUrl;
}