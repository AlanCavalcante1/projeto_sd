package com.github.msfatura.config;

import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String FATURA_FECHADA_FILA = "fatura-fechada-fila";
    public static final String PAGAMENTO_FATURA_EXCHANGE = "pagamento-fatura-exchange";

    @Bean
    public Queue faturaFechadaQueue() {
        return new Queue(FATURA_FECHADA_FILA, true);
    }

    @Bean
    public FanoutExchange pagamentoFaturaExchange() {
        return new FanoutExchange(PAGAMENTO_FATURA_EXCHANGE);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
