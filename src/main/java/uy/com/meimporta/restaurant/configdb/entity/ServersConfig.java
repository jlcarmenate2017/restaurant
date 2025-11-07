package uy.com.meimporta.restaurant.configdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "servers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServersConfig {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String host;

  @Column(nullable = false)
  private Integer port;

  @Column(name = "username")
  private String username = "postgres";

  @Column(name = "password")
  private String password = "postgres";

  @Column(name = "database_name", nullable = false)
  private String database;

  @Column(name = "driver_class")
  private String driverClass = "org.postgresql.Driver";

  @Column(name = "max_pool_size")
  private Integer maxPoolSize = 10;

  @Column(name = "min_pool_size")  
  private Integer minPoolSize = 2;

  @Column(name = "connection_timeout")
  private Long connectionTimeout = 30000L;

  @Column(name = "ssl_enabled")
  private Boolean sslEnabled = false;

  @Column(name = "server_timezone")
  private String serverTimezone = "UTC";

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;
}