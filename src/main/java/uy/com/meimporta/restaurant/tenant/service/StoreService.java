package uy.com.meimporta.restaurant.tenant.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import uy.com.meimporta.restaurant.common.services.BaseAuditableCRUDService;
import uy.com.meimporta.restaurant.tenant.dto.admin.StoreDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.Store;
import uy.com.meimporta.restaurant.tenant.mapper.StoreMapper;
import uy.com.meimporta.restaurant.tenant.repositories.admin.StoreRepository;

@Slf4j
@Service
public class StoreService extends BaseAuditableCRUDService<Store, StoreDTO> {
  public StoreService(StoreRepository repository, @Qualifier("storeMapperImpl") StoreMapper mapper) {
    super(repository, mapper);
  }
}