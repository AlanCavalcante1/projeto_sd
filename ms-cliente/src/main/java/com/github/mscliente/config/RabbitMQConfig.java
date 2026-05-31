package com.github.mscliente.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String PIX_TRANSFERENCIA_FILA = "pix-transferencia-fila";
    public static final String PAGAMENTO_FATURA_EXCHANGE = "pagamento-fatura-exchange";
    public static final String PAGAMENTO_FATURA_CLIENTE_FILA = "pagamento-fatura-cliente-fila";
    public static final String CARGA_CARTAO_FILA = "carga-cartao-fila";

    @Bean
    public Queue pixTransferenciaQueue() {
        return new Queue(PIX_TRANSFERENCIA_FILA, true);
    }

    @Bean
    public FanoutExchange pagamentoFaturaExchange() {
        return new FanoutExchange(PAGAMENTO_FATURA_EXCHANGE);
    }

    @Bean
    public Queue pagamentoFaturaClienteQueue() {
        return new Queue(PAGAMENTO_FATURA_CLIENTE_FILA, true);
    }

    @Bean
    public Binding bindPagamentoFaturaCliente(Queue pagamentoFaturaClienteQueue, FanoutExchange pagamentoFaturaExchange) {
        return BindingBuilder.bind(pagamentoFaturaClienteQueue).to(pagamentoFaturaExchange);
    }

    @Bean
    public Queue cargaCartaoQueue() {
        return new Queue(CARGA_CARTAO_FILA, true);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        return converter;
    }
}
