package com.github.mscartao.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String FATURA_FECHADA_FILA = "fatura-fechada-fila";
    public static final String PAGAMENTO_FATURA_EXCHANGE = "pagamento-fatura-exchange";
    public static final String PAGAMENTO_FATURA_CARTAO_FILA = "pagamento-fatura-cartao-fila";
    public static final String CARGA_CARTAO_FILA = "carga-cartao-fila";

    @Bean
    public Queue faturaFechadaQueue() {
        return new Queue(FATURA_FECHADA_FILA, true);
    }

    @Bean
    public FanoutExchange pagamentoFaturaExchange() {
        return new FanoutExchange(PAGAMENTO_FATURA_EXCHANGE);
    }

    @Bean
    public Queue pagamentoFaturaCartaoQueue() {
        return new Queue(PAGAMENTO_FATURA_CARTAO_FILA, true);
    }

    @Bean
    public Binding bindPagamentoFaturaCartao(Queue pagamentoFaturaCartaoQueue, FanoutExchange pagamentoFaturaExchange) {
        return BindingBuilder.bind(pagamentoFaturaCartaoQueue).to(pagamentoFaturaExchange);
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
