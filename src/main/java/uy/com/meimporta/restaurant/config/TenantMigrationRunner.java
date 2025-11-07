package uy.com.meimporta.restaurant.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uy.com.meimporta.restaurant.configdb.entity.TenantConfig;
import uy.com.meimporta.restaurant.configdb.repository.TenantConfigRepository;

import java.util.List;

/**
 * Ejecuta migraciones de Flyway en todos los tenants al iniciar la aplicación
 */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(
    name = "application.flyway.tenant-migrations.enabled",
    havingValue = "true",
    matchIfMissing = false
)
public class TenantMigrationRunner implements ApplicationRunner {

    private final TenantConfigRepository tenantConfigRepository;
    private final FlywayMigrationService flywayMigrationService;

    @Override
    @Transactional("configTransactionManager")
    public void run(ApplicationArguments args) {
        log.info("=== Iniciando migraciones de tenants ===");

        try {
            List<TenantConfig> activeTenants = tenantConfigRepository.findByActiveTrue();

            if (activeTenants.isEmpty()) {
                log.warn("No se encontraron tenants activos para migrar");
                return;
            }

            log.info("Se encontraron {} tenants activos", activeTenants.size());

            for (TenantConfig tenant : activeTenants) {
                try {
                    log.info("Procesando tenant: {} ({})", tenant.getTenantId(), tenant.getName());
                    flywayMigrationService.migrateAllSchemas(tenant);
                    log.info("Tenant {} migrado exitosamente", tenant.getTenantId());
                } catch (Exception e) {
                    log.error("Error al migrar tenant: {}", tenant.getTenantId(), e);
                    // Continúa con el siguiente tenant en lugar de fallar completamente
                }
            }

            log.info("=== Migraciones de tenants completadas ===");

        } catch (Exception e) {
            log.error("Error crítico durante las migraciones de tenants", e);
            throw new RuntimeException("Error al ejecutar migraciones de tenants", e);
        }
    }
}