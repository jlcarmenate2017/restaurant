package uy.com.meimporta.restaurant.tenant.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.com.meimporta.restaurant.common.controllers.BaseRestCRUDController;
import uy.com.meimporta.restaurant.tenant.dto.admin.StoreDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.Store;
import uy.com.meimporta.restaurant.tenant.service.StoreService;

@Slf4j
@RestController
@RequestMapping("/api/admin/store")
@PreAuthorize("hasRole('ROLE_APP')")
@Tag(name = "Admin Store Resources")
public class StoreController extends BaseRestCRUDController<Store, StoreDTO, StoreService> {
    public StoreController(StoreService service) {
        super(service);
    }
}