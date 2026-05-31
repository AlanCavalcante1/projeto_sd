package com.github.mscliente.listener;

import com.github.mscliente.config.RabbitMQConfig;
import com.github.mscliente.event.CargaCartaoEvent;
import com.github.mscliente.event.PagamentoFaturaEvent;
import com.github.mscliente.event.PixTransferEvent;
import com.github.mscliente.service.ClienteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RabbitMQListener {

    private final ClienteService clienteService;

    @RabbitListener(queues = RabbitMQConfig.PIX_TRANSFERENCIA_FILA)
    public void handlePixTransfer(PixTransferEvent event) {
        log.info("Recebido evento de transferência PIX: De {} para {} no valor de {}", 
                event.getOriginCustomerId(), event.getDestinationCustomerId(), event.getAmount());
        try {
            clienteService.executePixTransfer(event.getOriginCustomerId(), event.getDestinationCustomerId(), event.getAmount());
        } catch (Exception e) {
            log.error("Erro ao processar transferência PIX: {}", e.getMessage());
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.PAGAMENTO_FATURA_CLIENTE_FILA)
    public void handlePagamentoFatura(PagamentoFaturaEvent event) {
        log.info("Recebido evento de pagamento de fatura para o cliente: {} via {}", 
                event.getCustomerId(), event.getMethod());
        
        // Apenas debitar do banco se o método for BANK_BALANCE
        if ("BANK_BALANCE".equals(event.getMethod())) {
            try {
                clienteService.updateBalance(event.getCustomerId(), event.getAmount().negate());
                log.info("Débito bancário de fatura realizado com sucesso!");
            } catch (Exception e) {
                log.error("Erro ao debitar saldo bancário para fatura: {}", e.getMessage());
                throw e;
            }
        }
    }

    @RabbitListener(queues = RabbitMQConfig.CARGA_CARTAO_FILA)
    public void handleCargaCartao(CargaCartaoEvent event) {
        log.info("Recebido evento de carga de cartão para o cliente: {} no valor de {}", 
                event.getCustomerId(), event.getAmount());
        try {
            clienteService.updateBalance(event.getCustomerId(), event.getAmount().negate());
            log.info("Débito bancário de carga de cartão realizado com sucesso!");
        } catch (Exception e) {
            log.error("Erro ao debitar saldo bancário para carga de cartão: {}", e.getMessage());
            throw e;
        }
    }
}
