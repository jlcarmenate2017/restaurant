package uy.com.meimporta.restaurant.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Component
@RequiredArgsConstructor
@Slf4j
public class ModularSchemaManager {

  public void createModuleSchemaIfNotExists(DataSource dataSource, String schema) {
    try (Connection connection = dataSource.getConnection();
         Statement statement = connection.createStatement()) {
      log.debug("Creando esquema para módulo: {}", schema);
      String createSchemaSQL = String.format("CREATE SCHEMA IF NOT EXISTS %s", schema);
      statement.execute(createSchemaSQL);

      log.info("Esquema '{}' creado o ya existe", schema);

    } catch (SQLException e) {
      log.error("Error creando esquema '{}': {}", schema, e.getMessage());
    }
  }

  public void initializeModuleSchema(DataSource dataSource, String schema) {
    try (Connection connection = dataSource.getConnection();
         Statement statement = connection.createStatement()) {
      statement.execute("SET search_path TO " + schema);
      log.info("Tablas initializations para el módulo '{}'", schema);
    } catch (SQLException e) {
      log.error("Error inicializando tablas para módulo '{}': {}", schema, e.getMessage(), e);
      throw new RuntimeException("No se pudieron inicializar las tablas para el módulo: " + schema, e);
    }
  }
}