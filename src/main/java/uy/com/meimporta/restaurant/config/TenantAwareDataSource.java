package uy.com.meimporta.restaurant.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

/**
 * DataSource que resuelve dinámicamente la conexión basada en el tenant actual
 */
@RequiredArgsConstructor
@Slf4j
public class TenantAwareDataSource implements DataSource {

    private final DataSourceManager dataSourceManager;
    private final TenantModuleResolver tenantModuleResolver;

    @Override
    public Connection getConnection() throws SQLException {
        String tenantId = tenantModuleResolver.getCurrentTenantId();
        
        if (tenantId == null) {
            throw new SQLException("No hay tenants disponibles durante inicialización de Spring - esto es normal durante startup");
           // return getStartupFallbackConnection();
        }

        DataSource tenantDataSource = dataSourceManager.getTenantDataSource(tenantId);
        Connection connection = tenantDataSource.getConnection();
        connection.createStatement().execute("SET search_path TO " + tenantId + ", public");
        log.debug("Search path configurado para tenant: {} módulo: {}", tenantId, tenantId);
        
        return connection;
    }

    private Connection getStartupFallbackConnection() throws SQLException {
        try {
            String fallbackTenant = dataSourceManager.getFirstAvailableTenant();
            if (fallbackTenant != null) {
                log.debug("Usando tenant de fallback para metadata: {}", fallbackTenant);
                return dataSourceManager.getTenantDataSource(fallbackTenant).getConnection();
            }
        } catch (Exception e) {
            log.warn("No se pudo obtener tenant de fallback durante startup: {}", e.getMessage());
        }

        throw new SQLException("No hay tenants disponibles durante inicialización de Spring - esto es normal durante startup");
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return getConnection();
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
        String tenantId = tenantModuleResolver.getCurrentTenantId();
        if (tenantId != null) {
            return dataSourceManager.getTenantDataSource(tenantId).getLogWriter();
        }
        return null;
    }

    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
        String tenantId = tenantModuleResolver.getCurrentTenantId();
        if (tenantId != null) {
            dataSourceManager.getTenantDataSource(tenantId).setLogWriter(out);
        }
    }

    @Override
    public int getLoginTimeout() throws SQLException {
        String tenantId = tenantModuleResolver.getCurrentTenantId();
        if (tenantId != null) {
            return dataSourceManager.getTenantDataSource(tenantId).getLoginTimeout();
        }
        return 0;
    }

    @Override
    public void setLoginTimeout(int seconds) throws SQLException {
        String tenantId = tenantModuleResolver.getCurrentTenantId();
        if (tenantId != null) {
            dataSourceManager.getTenantDataSource(tenantId).setLoginTimeout(seconds);
        }
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException("getParentLogger no soportado");
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        String tenantId = tenantModuleResolver.getCurrentTenantId();
        if (tenantId != null) {
            return dataSourceManager.getTenantDataSource(tenantId).unwrap(iface);
        }
        throw new SQLException("No se pudo resolver tenant para unwrap");
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        String tenantId = tenantModuleResolver.getCurrentTenantId();
        if (tenantId != null) {
            return dataSourceManager.getTenantDataSource(tenantId).isWrapperFor(iface);
        }
        return false;
    }
}