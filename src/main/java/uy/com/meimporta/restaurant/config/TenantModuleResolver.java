package uy.com.meimporta.restaurant.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import uy.com.meimporta.restaurant.interceptors.TenantContextHolder;

@Component
@RequiredArgsConstructor
@Slf4j
public class TenantModuleResolver {

    public String getCurrentTenantId() {
        return TenantContextHolder.getContext().getTenantId();
    }
}