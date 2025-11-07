package uy.com.meimporta.restaurant.configdb.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uy.com.meimporta.restaurant.configdb.entity.TenantConfig;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantConfigRepository extends JpaRepository<TenantConfig, Long> {

  Optional<TenantConfig> findByTenantId(String tenantId);

  List<TenantConfig> findByActiveTrue();
}