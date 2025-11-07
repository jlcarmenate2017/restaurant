package uy.com.meimporta.restaurant.configdb.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "tenants")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantConfig {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "tenant_id", unique = true, nullable = false)
  private String tenantId;

  @Column(nullable = false)
  private String name;

  private String email;

  @Column(nullable = false)
  private boolean active;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "server_id", nullable = false)
  @ToString.Exclude
  private ServersConfig server;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  /**
   * Construye la URL JDBC completa para este tenant
   */
  public String buildJdbcUrl() {
    StringBuilder url = new StringBuilder();

    if ("org.postgresql.Driver".equals(server.getDriverClass())) {
      url.append("jdbc:postgresql://")
              .append(server.getHost())
              .append(":")
              .append(server.getPort())
              .append("/")
              .append(server.getDatabase());

      if (server.getSslEnabled() != null && server.getSslEnabled()) {
        url.append("?sslmode=require");
      } else {
        url.append("?sslmode=disable");
      }

      if (server.getServerTimezone() != null && !server.getServerTimezone().isEmpty()) {
        url.append("&serverTimezone=").append(server.getServerTimezone());
      }
    }
    return url.toString();
  }

  public String buildAdminJdbcUrl() {
    StringBuilder url = new StringBuilder();

    if ("org.postgresql.Driver".equals(server.getDriverClass())) {
      url.append("jdbc:postgresql://")
              .append(server.getHost())
              .append(":")
              .append(server.getPort())
              .append("/postgres");

      if (server.getSslEnabled() != null && server.getSslEnabled()) {
        url.append("?sslmode=require");
      } else {
        url.append("?sslmode=disable");
      }
    }

    return url.toString();
  }

  public boolean isValid() {
    return tenantId != null && !tenantId.trim().isEmpty() &&
            server.getHost() != null && !server.getHost().trim().isEmpty() &&
            server.getPort() != null && server.getPort() > 0 &&
            server.getDatabase() != null && !server.getDatabase().trim().isEmpty() &&
            server.getUsername() != null && !server.getUsername().trim().isEmpty() &&
            server.getPassword() != null;
  }

  public String getServerIdentifier() {
    return server.getHost() + ":" + server.getPort();
  }
}