package com.github.mspix.controller;

import com.github.mspix.dto.PixTransferRequest;
import com.github.mspix.model.PixPayment;
import com.github.mspix.service.PixService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pix")
@RequiredArgsConstructor
public class PixController {

    private final PixService service;

    @PostMapping("/transfer")
    public ResponseEntity<PixPayment> transfer(@RequestBody PixTransferRequest request) {
        return ResponseEntity.ok(service.transfer(request));
    }
}
