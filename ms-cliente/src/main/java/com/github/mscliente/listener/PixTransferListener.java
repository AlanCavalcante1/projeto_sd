package com.github.mscliente.listener;

import com.github.mscliente.config.RabbitMQConfig;
import com.github.mscliente.event.PixTransferEvent;
import com.github.mscliente.service.ClienteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PixTransferListener {

    private final ClienteService clienteService;

    @RabbitListener(queues = RabbitMQConfig.PIX_TRANSFERENCIA_FILA)
    public void handlePixTransfer(PixTransferEvent event) {
        log.info("Recebido evento de transferência PIX: De {} para {} no valor de {}", 
                event.getOriginCustomerId(), event.getDestinationCustomerId(), event.getAmount());
        
        try {
            clienteService.executePixTransfer(event.getOriginCustomerId(), event.getDestinationCustomerId(), event.getAmount());
            log.info("Transferência PIX executada com sucesso!");
        } catch (Exception e) {
            log.error("Erro ao processar transferência PIX: {}", e.getMessage());
            // O RabbitMQ fará retry automático se lançarmos a exceção
            throw e;
        }
    }
}
