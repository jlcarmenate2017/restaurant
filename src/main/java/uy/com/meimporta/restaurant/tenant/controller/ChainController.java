package uy.com.meimporta.restaurant.tenant.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.com.meimporta.restaurant.common.controllers.BaseRestCRUDController;
import uy.com.meimporta.restaurant.tenant.dto.admin.ChainDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.Chain;
import uy.com.meimporta.restaurant.tenant.service.ChainService;

@Slf4j
@RestController
@RequestMapping("/api/admin/chain")
@PreAuthorize("hasRole('ROLE_APP')")
@Tag(name = "Admin Chain Resources")
public class ChainController extends BaseRestCRUDController<Chain, ChainDTO, ChainService> {
    public ChainController(ChainService service) {
        super(service);
    }
}