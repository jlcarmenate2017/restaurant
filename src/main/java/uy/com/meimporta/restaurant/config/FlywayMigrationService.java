package uy.com.meimporta.restaurant.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.stereotype.Service;
import uy.com.meimporta.restaurant.configdb.entity.TenantConfig;

import javax.sql.DataSource;

@Service
@RequiredArgsConstructor
@Slf4j
public class FlywayMigrationService {

    private final DataSourceManager dataSourceManager;

    /**
     * Ejecuta migraciones en todos los schemas de un tenant
     */
    public void migrateAllSchemas(TenantConfig tenantConfig) {
        log.info("Iniciando migraciones para tenant: {}", tenantConfig.getTenantId());
        try {
            migrateSchema(tenantConfig);
        } catch (Exception e) {
            log.error("Error migrando schema {} para tenant {}",
                    tenantConfig.getTenantId(), tenantConfig.getTenantId(), e);
            throw new RuntimeException(
                    String.format("Error en migración del schema %s para tenant %s",
                            tenantConfig.getTenantId(), tenantConfig.getTenantId()), e);
        }
        log.info("Migraciones completadas para tenant: {}", tenantConfig.getTenantId());
    }

    /**
     * Ejecuta migraciones en un schema específico de un tenant
     */
    public void migrateSchema(TenantConfig tenantConfig) {
        log.info("Migrando schema {} para tenant {}",
                tenantConfig.getTenantId(), tenantConfig.getTenantId());

        DataSource dataSource = dataSourceManager.getTenantDataSource(tenantConfig.getTenantId());

        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/tenant")
                .schemas(tenantConfig.getTenantId())
                .defaultSchema(tenantConfig.getTenantId())
                .baselineOnMigrate(true)
                .table("flyway_schema_history_" + tenantConfig.getTenantId())
                .load();

        int migrationsApplied = flyway.migrate().migrationsExecuted;

        log.info("Schema {} para tenant {} migrado. Migraciones aplicadas: {}",
                tenantConfig.getTenantId(), tenantConfig.getTenantId(), migrationsApplied);
    }

    /**
     * Valida el estado de las migraciones de un tenant
     */
    public void validateTenantMigrations(String tenantId) {
        log.info("Validando migraciones para tenant: {}", tenantId);

        DataSource dataSource = dataSourceManager.getTenantDataSource(tenantId);
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/tenant")
                .schemas(tenantId)
                .defaultSchema(tenantId)
                .table("flyway_schema_history_" + tenantId)
                .load();

        flyway.validate();
        log.info("Validación exitosa para schema {} del tenant {}",
                tenantId, tenantId);
    }

    /**
     * Obtiene información del estado de migraciones de un tenant
     */
    public void infoTenantMigrations(String tenantId) {
        DataSource dataSource = dataSourceManager.getTenantDataSource(tenantId);
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/tenant")
                .schemas(tenantId)
                .defaultSchema(tenantId)
                .table("flyway_schema_history_" + tenantId)
                .load();

        var info = flyway.info();
        log.info("Estado de migraciones para schema {} del tenant {}: {} migraciones aplicadas, {} pendientes",
                tenantId, tenantId,
                info.applied().length,
                info.pending().length);
    }
}