package uy.com.meimporta.restaurant.configdb.services.listeners;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponse;
import uy.com.meimporta.restaurant.configdb.services.RedisUtilService;
import uy.com.meimporta.restaurant.exception.TerminalAlreadyUsedException;
import uy.com.meimporta.restaurant.interceptors.TenantContextHolder;
import uy.com.meimporta.restaurant.tenant.entities.admin.Terminal;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class TerminalUsed implements TerminalListener {
  private final RedisUtilService redisUtilService;

  @Override
  public void validate(String userId, Terminal terminal) {
    String userIdServer =
        redisUtilService.getTerminal(
            TenantContextHolder.getContext().getTenantId(),
            terminal.getId());
    if (userIdServer != null && !userIdServer.equals(userId)) {
      LoginResponse response =
          redisUtilService.getUser(userId);
      if (response != null && response.getRefreshToken().getExpiresAt().after(new Date())) {
        throw new TerminalAlreadyUsedException();
      }
    }
  }
}
