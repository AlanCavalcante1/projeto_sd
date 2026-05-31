package com.github.msfatura.clients;

import com.github.msfatura.dto.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "ms-cliente")
public interface ClienteClient {

    @GetMapping("/api/customers/{id}")
    CustomerResponse getCustomerById(@PathVariable("id") Long id);

    @PostMapping("/api/customers/{id}/interno/update-balance")
    void updateBalance(@PathVariable("id") Long id, @RequestParam("amount") BigDecimal amount);
}
