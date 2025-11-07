package uy.com.meimporta.restaurant.configdb.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import uy.com.meimporta.restaurant.config.DataSourceManager;
import uy.com.meimporta.restaurant.configdb.repository.TenantConfigRepository;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/diagnostic")
@RequiredArgsConstructor
@Slf4j
public class DiagnosticController {
    private final TenantConfigRepository tenantConfigRepository;
    private final DataSourceManager dataSourceManager;

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            result.put("status", "UP");
            result.put("timestamp", System.currentTimeMillis());
            result.put("architecture", "DB per Tenant + Business Module Schemas");
            
            // Contar tenants configurados
            long tenantCount = tenantConfigRepository.count();
            result.put("tenants_configured", tenantCount);
            
            log.info("Health check ejecutado - Tenants: {}", tenantCount);
            
        } catch (Exception e) {
            log.error("Error en health check", e);
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    /**
     * Obtiene estadísticas de todos los servidores de base de datos configurados
     */
    @GetMapping("/servers/statistics")
    public Map<String, Object> getServerStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Map<String, Integer> serverStats = dataSourceManager.getServerStatistics();
            Map<String, String> tenantServers = dataSourceManager.getActiveTenantServers();
            
            result.put("server_statistics", serverStats);
            result.put("tenant_server_mapping", tenantServers);
            result.put("total_servers", serverStats.size());
            result.put("total_active_tenants", tenantServers.size());
            
            log.info("Estadísticas de servidores solicitadas - {} servidores activos", serverStats.size());
            
        } catch (Exception e) {
            log.error("Error obteniendo estadísticas de servidores", e);
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    /**
     * Verifica la conectividad de todos los servidores de base de datos
     */
    @GetMapping("/servers/connectivity")
    public Map<String, Object> checkServersConnectivity() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Map<String, Boolean> serverConnectivity = dataSourceManager.checkAllServersConnectivity();
            
            long connectedServers = serverConnectivity.values().stream()
                    .mapToLong(connected -> connected ? 1 : 0)
                    .sum();
            
            result.put("server_connectivity", serverConnectivity);
            result.put("total_servers", serverConnectivity.size());
            result.put("connected_servers", connectedServers);
            result.put("disconnected_servers", serverConnectivity.size() - connectedServers);
            result.put("all_servers_healthy", connectedServers == serverConnectivity.size());
            
            log.info("Verificación de conectividad completada - {}/{} servidores conectados", 
                    connectedServers, serverConnectivity.size());
            
        } catch (Exception e) {
            log.error("Error verificando conectividad de servidores", e);
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    /**
     * Endpoint de monitoreo para dashboards
     */
    @GetMapping("/monitoring/dashboard")
    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Map<String, Integer> serverStats = dataSourceManager.getServerStatistics();
            Map<String, Boolean> serverConnectivity = dataSourceManager.checkAllServersConnectivity();
            Map<String, String> tenantServers = dataSourceManager.getActiveTenantServers();
            
            // Métricas generales
            result.put("total_servers", serverStats.size());
            result.put("total_tenants", tenantServers.size());
            result.put("total_databases", dataSourceManager.getDatabaseConnections());

            // Estado de salud
            long healthyServers = serverConnectivity.values().stream()
                    .mapToLong(connected -> connected ? 1 : 0)
                    .sum();
            
            result.put("healthy_servers", healthyServers);
            result.put("unhealthy_servers", serverStats.size() - healthyServers);
            result.put("health_percentage", serverStats.size() > 0 ? 
                    (healthyServers * 100.0 / serverStats.size()) : 100.0);
            
            // Distribución por servidor
            result.put("tenants_per_server", serverStats);
            
            // Estado general del sistema
            result.put("system_status", healthyServers == serverStats.size() ? "HEALTHY" : "DEGRADED");
            result.put("timestamp", System.currentTimeMillis());
            
            log.debug("Métricas de dashboard generadas");
            
        } catch (Exception e) {
            log.error("Error generando métricas de dashboard", e);
            result.put("error", e.getMessage());
            result.put("system_status", "ERROR");
        }
        
        return result;
    }
}