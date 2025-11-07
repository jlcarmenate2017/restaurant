package uy.com.meimporta.restaurant.configdb.services.listeners;

import uy.com.meimporta.restaurant.tenant.entities.admin.Terminal;

public interface TerminalListener {
  void validate(String userId, Terminal terminal);
}
