package uy.com.meimporta.restaurant.tenant.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uy.com.meimporta.restaurant.common.services.BaseAuditableCRUDService;
import uy.com.meimporta.restaurant.exception.TerminalNotFoundException;
import uy.com.meimporta.restaurant.tenant.dto.admin.TerminalDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.Terminal;
import uy.com.meimporta.restaurant.tenant.mapper.TerminalMapper;
import uy.com.meimporta.restaurant.tenant.repositories.admin.TerminalRepository;

@Slf4j
@Service
public class TerminalService extends BaseAuditableCRUDService<Terminal, TerminalDTO> {
  public TerminalService(TerminalRepository repository,
                         @Qualifier("terminalMapperImpl") TerminalMapper mapper) {
    super(repository, mapper);
  }

  @Transactional(readOnly = true)
  public Terminal getTerminal(Long posId) {
    return ((TerminalRepository)repository).findByIdWithStoreAndChain(posId)
            .orElseThrow(TerminalNotFoundException::new);
  }

}