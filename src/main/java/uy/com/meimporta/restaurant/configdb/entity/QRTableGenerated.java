package uy.com.meimporta.restaurant.configdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import uy.com.meimporta.restaurant.tenant.entities.admin.StoreTable;

@Entity
@Table(name = "admin_qr_store_generated")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QRTableGenerated {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;
  @Column(name = "tenant_id")
  private String tenantId;
  @Column(name = "table_id")
  private Long tableId;
}