package com.github.mspix.clients;

import com.github.mspix.dto.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "ms-cliente")
public interface CustomerClient {

    @GetMapping("/api/customers/pix/{pixKey}")
    CustomerResponse findByPixKey(@PathVariable("pixKey") String pixKey);

    @GetMapping("/api/customers/{id}")
    CustomerResponse findById(@PathVariable("id") Long id);

    @PostMapping("/api/customers/{id}/interno/update-balance")
    void updateBalance(@PathVariable("id") Long id, @RequestParam("amount") BigDecimal amount);
}
