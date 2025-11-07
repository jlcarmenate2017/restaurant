package uy.com.meimporta.restaurant.tenant.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.com.meimporta.restaurant.configdb.services.QrTableService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/qr-table")
@PreAuthorize("hasRole('ROLE_APP')")
public class QrTableController {
    private final QrTableService service;

    @GetMapping("/generate/{tableId}")
    public ResponseEntity<byte[]> generateQRCode(@PathVariable Long tableId) {
        try {
            byte[] qrCode = service.generateQRCodeByTable(tableId);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            return new ResponseEntity<>(qrCode, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}