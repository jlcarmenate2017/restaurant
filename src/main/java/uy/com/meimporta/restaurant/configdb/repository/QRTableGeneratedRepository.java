package uy.com.meimporta.restaurant.configdb.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uy.com.meimporta.restaurant.configdb.entity.QRTableGenerated;

@Repository
public interface QRTableGeneratedRepository extends JpaRepository<QRTableGenerated, String> {
  void deleteByTableIdAndTenantId(Long tableId, String tenantId);
}