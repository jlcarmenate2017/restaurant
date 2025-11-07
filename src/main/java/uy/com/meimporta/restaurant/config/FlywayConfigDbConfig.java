package uy.com.meimporta.restaurant.config;

import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import javax.sql.DataSource;

@Configuration
@Slf4j
public class FlywayConfigDbConfig {

  @Bean(initMethod = "migrate")
  @DependsOn("configDataSource")
  public Flyway configFlyway(@Qualifier("configDataSource") DataSource dataSource) {
    log.info("Configurando Flyway para Config DB");

    return Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration/config")
            .schemas("public")
            .baselineOnMigrate(true)
            .table("flyway_schema_history_config")
            .load();
  }
}
