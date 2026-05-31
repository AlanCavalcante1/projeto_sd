package com.github.mscliente.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String PIX_TRANSFERENCIA_FILA = "pix-transferencia-fila";
    public static final String PAGAMENTO_FATURA_FILA = "pagamento-fatura-fila";
    public static final String CARGA_CARTAO_FILA = "carga-cartao-fila";

    @Bean
    public Queue pixTransferenciaQueue() {
        return new Queue(PIX_TRANSFERENCIA_FILA, true);
    }

    @Bean
    public Queue pagamentoFaturaQueue() {
        return new Queue(PAGAMENTO_FATURA_FILA, true);
    }

    @Bean
    public Queue cargaCartaoQueue() {
        return new Queue(CARGA_CARTAO_FILA, true);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
