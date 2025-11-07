package uy.com.meimporta.restaurant.tenant.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import uy.com.meimporta.restaurant.common.services.BaseAuditableCRUDService;
import uy.com.meimporta.restaurant.tenant.dto.admin.StoreTableDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.StoreTable;
import uy.com.meimporta.restaurant.tenant.mapper.StoreTableMapper;
import uy.com.meimporta.restaurant.tenant.repositories.admin.StoreTableRepository;

@Slf4j
@Service
public class StoreTableService extends BaseAuditableCRUDService<StoreTable, StoreTableDTO> {
  public StoreTableService(StoreTableRepository repository,
                           @Qualifier("storeTableMapperImpl") StoreTableMapper mapper) {
    super(repository, mapper);
  }
}