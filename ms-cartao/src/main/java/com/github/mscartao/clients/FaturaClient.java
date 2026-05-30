package com.github.mscartao.clients;

import com.github.mscartao.dto.CartaoDetailsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "ms-fatura")
public interface FaturaClient {

    @GetMapping("/api/faturas/customer/{customerId}")
    List<CartaoDetailsResponse.FaturaDTO> getFaturasByCustomerId(@PathVariable("customerId") Long customerId);
}
