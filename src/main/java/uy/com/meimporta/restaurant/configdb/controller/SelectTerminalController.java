package uy.com.meimporta.restaurant.configdb.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponse;
import uy.com.meimporta.restaurant.configdb.services.UserService;

@Slf4j
@AllArgsConstructor
@RestController
@Tag(name = "Select Terminal Resources")
@RequestMapping("/terminal")
public class SelectTerminalController {
  private final UserService userService;

  @PostMapping("/select/{posId}")
  @PreAuthorize("hasRole('ROLE_TOKEN') && hasRole('ROLE_LOGIN')")
  public ResponseEntity<LoginResponse> selectTerminal(@PathVariable Long posId) {
    return ResponseEntity.ok(userService.selectTerminal(posId));
  }

}
