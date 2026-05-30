package com.github.mscliente.clients;

import com.github.mscliente.dto.CartaoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@FeignClient(name = "ms-cartao")
public interface CartaoClient {

    @GetMapping("/api/cartoes/customer/{customerId}")
    CartaoDTO findByCustomerId(@PathVariable("customerId") Long customerId);
}
