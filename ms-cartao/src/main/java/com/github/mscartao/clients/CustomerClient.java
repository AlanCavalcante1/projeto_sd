package com.github.mscartao.clients;

import com.github.mscartao.dto.CartaoDetailsResponse;
import com.github.mscartao.dto.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = "ms-cliente")
public interface CustomerClient {

    @GetMapping("/api/customers/{id}")
    CustomerResponse findById(@PathVariable("id") Long id);

    @PostMapping("/api/customers/{id}/interno/update-balance")
    void updateBalance(@PathVariable("id") Long id, @RequestParam("amount") BigDecimal amount);
}
