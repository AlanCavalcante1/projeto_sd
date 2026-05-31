package com.github.mscartao.listener;

import com.github.mscartao.config.RabbitMQConfig;
import com.github.mscartao.event.FaturaFechadaEvent;
import com.github.mscartao.event.PagamentoFaturaEvent;
import com.github.mscartao.service.CartaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class RabbitMQListener {

    private final CartaoService cartaoService;

    @RabbitListener(queues = RabbitMQConfig.FATURA_FECHADA_FILA)
    public void handleFaturaFechada(FaturaFechadaEvent event) {
        log.info("Recebido evento de fatura fechada para o cliente: {}", event.getCustomerId());
        try {
            cartaoService.closeCard(event.getCustomerId());
        } catch (Exception e) {
            log.error("Erro ao processar fechamento de fatura: {}", e.getMessage());
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.PAGAMENTO_FATURA_CARTAO_FILA)
    public void handlePagamentoFatura(PagamentoFaturaEvent event) {
        log.info("Recebido evento de pagamento de fatura para o cliente: {} no valor de {}", 
                event.getCustomerId(), event.getAmount());
        
        try {
            boolean useDeposit = "CARD_DEPOSIT".equals(event.getMethod());
            cartaoService.payInvoiceInternal(event.getCustomerId(), event.getAmount(), useDeposit);
            log.info("Pagamento de fatura processado no cartão com sucesso!");
        } catch (Exception e) {
            log.error("Erro ao processar pagamento de fatura no cartão: {}", e.getMessage());
            throw e;
        }
    }
}
