package uy.com.meimporta.restaurant.tenant.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.com.meimporta.restaurant.common.controllers.BaseRestCRUDController;
import uy.com.meimporta.restaurant.tenant.dto.admin.TerminalDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.Terminal;
import uy.com.meimporta.restaurant.tenant.service.TerminalService;

@Slf4j
@RestController
@RequestMapping("/api/admin/terminal")
@PreAuthorize("hasRole('ROLE_APP')")
@Tag(name = "Admin Terminal Resources")
public class TerminalController extends BaseRestCRUDController<Terminal, TerminalDTO, TerminalService> {
    public TerminalController(TerminalService service) {
        super(service);
    }
}