package uy.com.meimporta.restaurant.tenant.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.com.meimporta.restaurant.common.controllers.BaseRestCRUDController;
import uy.com.meimporta.restaurant.tenant.dto.admin.StoreTableDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.StoreTable;
import uy.com.meimporta.restaurant.tenant.service.StoreTableService;

@Slf4j
@RestController
@RequestMapping("/api/admin/table")
@PreAuthorize("hasRole('ROLE_APP')")
@Tag(name = "Admin Tables Resources")
public class StoreTableController extends BaseRestCRUDController<StoreTable, StoreTableDTO, StoreTableService> {
    public StoreTableController(StoreTableService service) {
        super(service);
    }
}