package uy.com.meimporta.restaurant.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import uy.com.meimporta.restaurant.configdb.entity.TenantConfig;
import uy.com.meimporta.restaurant.configdb.repository.TenantConfigRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSourceManager {

  private final TenantConfigRepository tenantConfigRepository;
  private final ModularSchemaManager schemaManager;
  private final Map<Long, DataSource> databaseDataSourceMap = new ConcurrentHashMap<>();
  private final Map<String, DataSource> tenantDataSourceMap = new ConcurrentHashMap<>();

  @PostConstruct
  public void initialize() {
    log.info("Inicializando DataSources por Tenant desde Config DB...");

    try {
      List<TenantConfig> tenants = tenantConfigRepository.findByActiveTrue();
      log.info("Encontrados {} tenants para inicializar", tenants.size());

      for (TenantConfig tenant : tenants) {
        try {
          log.info("Iniciando configuración para tenant: {}", tenant.getTenantId());

          createTenantDatabaseIfNotExists(tenant);

          if (!databaseDataSourceMap.containsKey(tenant.getServer().getId())) {
            // PASO 2: Crear DataSource para conectarse a la base de datos del tenant
            DataSource dataSource = createTenantDataSource(tenant);
            log.info("DataSource creado para tenant: {}", tenant.getTenantId());

            // PASO 3: Verificar conectividad
            if (!testConnection(dataSource)) {
              log.warn("No se pudo conectar al tenant: {}, saltando...", tenant.getTenantId());
              continue;
            }
            log.info("Conexión verificada para tenant: {}", tenant.getTenantId());

            databaseDataSourceMap.put(tenant.getServer().getId(), dataSource);
            tenantDataSourceMap.put(tenant.getTenantId(), dataSource);

            log.info("Iniciando inicialización de módulos para tenant: {}", tenant.getTenantId());
            initializeTenantModules(tenant, dataSource);

            log.info("Tenant completamente configurado: {} ({}:{})",
                    tenant.getTenantId(), tenant.getServer().getHost(), tenant.getServer().getPort());
          } else {
            tenantDataSourceMap.put(tenant.getTenantId(), databaseDataSourceMap.get(tenant.getServer().getId()));
          }
        } catch (Exception e) {
          log.error("Error configurando tenant: {}", tenant.getTenantId(), e);
        }
      }

      log.info("Total tenants inicializados: {}", tenantDataSourceMap.size());

    } catch (Exception e) {
      log.error("Error durante la inicialización general de tenants", e);
    }
  }

  private boolean testConnection(DataSource dataSource) {
    try (Connection connection = dataSource.getConnection()) {
      return connection.isValid(5); // 5 segundos timeout
    } catch (SQLException e) {
      log.error("Error probando conexión: {}", e.getMessage());
      return false;
    }
  }

  private void createTenantDatabaseIfNotExists(TenantConfig tenant) {
    try {
      if (!tenant.isValid()) {
        log.error("Configuración inválida para tenant: {}", tenant.getTenantId());
        return;
      }

      HikariConfig adminConfig = new HikariConfig();
      adminConfig.setJdbcUrl(tenant.buildAdminJdbcUrl());
      adminConfig.setUsername(tenant.getServer().getUsername());
      adminConfig.setPassword(tenant.getServer().getPassword());
      adminConfig.setDriverClassName(tenant.getServer().getDriverClass());
      adminConfig.setMaximumPoolSize(1);

      try (HikariDataSource adminDataSource = new HikariDataSource(adminConfig);
           Connection connection = adminDataSource.getConnection();
           Statement statement = connection.createStatement()) {

        String createDbSQL = String.format("CREATE DATABASE \"%s\"", tenant.getServer().getDatabase());
        statement.execute(createDbSQL);
        log.info("Base de datos creada: {}", tenant.getServer().getDatabase());

      } catch (SQLException e) {
        if (e.getMessage().contains("already exists")) {
          log.debug("Base de datos ya existe: {}", tenant.getServer().getDatabase());
        } else {
          throw e;
        }
      }

    } catch (Exception e) {
      log.error("Error creando base de datos para tenant: {}", tenant.getTenantId(), e);
    }
  }

  private void initializeTenantModules(TenantConfig tenant, DataSource dataSource) {
    schemaManager.createModuleSchemaIfNotExists(dataSource, tenant.getTenantId());
    schemaManager.initializeModuleSchema(dataSource, tenant.getTenantId());
    log.info("Módulo {} inicializado para tenant: {}", tenant.getTenantId(), tenant.getTenantId());
  }

  /**
   * Obtiene DataSource para un tenant específico
   */
  public DataSource getTenantDataSource(String tenantId) {
    DataSource dataSource = tenantDataSourceMap.get(tenantId);
    if (dataSource == null) {
      throw new RuntimeException("DataSource no encontrado para tenant: " + tenantId);
    }
    return dataSource;
  }

  private DataSource createTenantDataSource(TenantConfig tenant) {
    HikariConfig config = new HikariConfig();
    config.setJdbcUrl(tenant.buildJdbcUrl());
    config.setUsername(tenant.getServer().getUsername());
    config.setPassword(tenant.getServer().getPassword());
    config.setDriverClassName(tenant.getServer().getDriverClass());
    config.setMaximumPoolSize(tenant.getServer().getMaxPoolSize());
    config.setMinimumIdle(tenant.getServer().getMinPoolSize());
    config.setConnectionTimeout(tenant.getServer().getConnectionTimeout());
    config.setIdleTimeout(600000);
    config.setMaxLifetime(1800000);
    config.setPoolName("TenantPool-" + tenant.getTenantId() + "-" + tenant.getServerIdentifier());
    config.addDataSourceProperty("cachePrepStmts", "true");
    config.addDataSourceProperty("prepStmtCacheSize", "250");
    config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
    config.addDataSourceProperty("useServerPrepStmts", "true");
    log.info("Creando DataSource para tenant: {} en servidor: {}",
            tenant.getTenantId(), tenant.getServerIdentifier());

    return new HikariDataSource(config);
  }

  public Map<String, Integer> getServerStatistics() {
    Map<String, Integer> serverStats = new HashMap<>();

    try {
      List<TenantConfig> tenants = tenantConfigRepository.findByActiveTrue();

      for (TenantConfig tenant : tenants) {
        String serverKey = tenant.getServerIdentifier();
        serverStats.put(serverKey, serverStats.getOrDefault(serverKey, 0) + 1);
      }

    } catch (Exception e) {
      log.error("Error obteniendo estadísticas de servidores", e);
    }

    return serverStats;
  }

  public Map<String, Boolean> checkAllServersConnectivity() {
    Map<String, Boolean> serverStatus = new HashMap<>();

    try {
      List<TenantConfig> tenants = tenantConfigRepository.findByActiveTrue();

      for (TenantConfig tenant : tenants) {
        String serverKey = tenant.getServerIdentifier();

        if (!serverStatus.containsKey(serverKey)) {
          boolean isConnected = testServerConnectivity(tenant);
          serverStatus.put(serverKey, isConnected);

          log.info("Servidor {} - Estado: {}", serverKey, isConnected ? "CONECTADO" : "DESCONECTADO");
        }
      }

    } catch (Exception e) {
      log.error("Error verificando conectividad de servidores", e);
    }

    return serverStatus;
  }

  private boolean testServerConnectivity(TenantConfig tenant) {
    try {
      HikariConfig testConfig = new HikariConfig();
      testConfig.setJdbcUrl(tenant.buildAdminJdbcUrl());
      testConfig.setUsername(tenant.getServer().getUsername());
      testConfig.setPassword(tenant.getServer().getPassword());
      testConfig.setDriverClassName(tenant.getServer().getDriverClass());
      testConfig.setMaximumPoolSize(1);
      testConfig.setConnectionTimeout(5000); // 5 segundos timeout

      try (HikariDataSource testDataSource = new HikariDataSource(testConfig);
           Connection connection = testDataSource.getConnection()) {

        return connection.isValid(3);

      }
    } catch (Exception e) {
      log.warn("Error probando conectividad al servidor {}: {}",
              tenant.getServerIdentifier(), e.getMessage());
      return false;
    }
  }

  public String getFirstAvailableTenant() {
    if (!tenantDataSourceMap.isEmpty()) {
      return tenantDataSourceMap.keySet().iterator().next();
    }
    return null;
  }

  public int getDatabaseConnections() {
    return databaseDataSourceMap.size();
  }

  public Map<String, String> getActiveTenantServers() {
    Map<String, String> tenantServers = new HashMap<>();

    try {
      List<TenantConfig> tenants = tenantConfigRepository.findByActiveTrue();

      for (TenantConfig tenant : tenants) {
        tenantServers.put(tenant.getTenantId(), tenant.getServerIdentifier());
      }

    } catch (Exception e) {
      log.error("Error obteniendo tenants activos", e);
    }

    return tenantServers;
  }
}