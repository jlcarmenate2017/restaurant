package uy.com.meimporta.restaurant.tenant.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import uy.com.meimporta.restaurant.common.services.BaseAuditableCRUDService;
import uy.com.meimporta.restaurant.tenant.dto.admin.ChainDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.Chain;
import uy.com.meimporta.restaurant.tenant.mapper.ChainMapper;
import uy.com.meimporta.restaurant.tenant.repositories.admin.ChainRepository;

@Slf4j
@Service
public class ChainService extends BaseAuditableCRUDService<Chain, ChainDTO> {
  public ChainService(ChainRepository repository, @Qualifier("chainMapperImpl") ChainMapper mapper) {
    super(repository, mapper);
  }
}