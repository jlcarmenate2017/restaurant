package uy.com.meimporta.restaurant.configdb.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.com.meimporta.restaurant.configdb.dto.Login;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponse;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponseBase;
import uy.com.meimporta.restaurant.configdb.services.UserService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "Auth Resources")
public class AuthController {
    private final UserService service;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(Login login) {
        return ResponseEntity.ok(service.login(login));
    }

    @PostMapping("/magic-link/{uuid}")
    public ResponseEntity<LoginResponseBase> magicLink(@PathVariable String uuid) {
        return ResponseEntity.ok(service.loginByMagicLink(uuid));
    }
}