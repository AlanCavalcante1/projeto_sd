package com.github.mscartao.listener;

import com.github.mscartao.config.RabbitMQConfig;
import com.github.mscartao.event.FaturaFechadaEvent;
import com.github.mscartao.service.CartaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FaturaFechadaListener {

    private final CartaoService cartaoService;

    @RabbitListener(queues = RabbitMQConfig.FATURA_FECHADA_FILA)
    public void handleFaturaFechada(FaturaFechadaEvent event) {
        log.info("Recebido evento de fatura fechada para o cliente: {}", event.getCustomerId());
        try {
            cartaoService.closeCard(event.getCustomerId());
            log.info("Cartão bloqueado com sucesso para o cliente: {}", event.getCustomerId());
        } catch (Exception e) {
            log.error("Erro ao processar bloqueio de cartão para o cliente: {}", event.getCustomerId(), e);
            // O RabbitMQ tentará processar novamente dependendo da configuração de retry
            throw e; 
        }
    }
}
