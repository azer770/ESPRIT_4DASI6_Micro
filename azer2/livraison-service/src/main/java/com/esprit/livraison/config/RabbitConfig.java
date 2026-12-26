package com.esprit.livraison.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitConfig {

    public static final String EXCHANGE = "ecommerce.events";

    public static final String RK_ORDER_CANCELLED = "order.cancelled";
    public static final String RK_PAYMENT_SUCCEEDED = "payment.succeeded";
    public static final String RK_PAYMENT_FAILED = "payment.failed";
    public static final String RK_DELIVERY_STATUS = "delivery.status.changed";

    public static final String Q_ORDER_CANCELLED = "livraison.order-cancelled";

    @Bean TopicExchange ecommerceExchange() { return new TopicExchange(EXCHANGE); }

    @Bean Queue orderCancelledQueue() { return QueueBuilder.durable(Q_ORDER_CANCELLED).build(); }

    @Bean Binding bindOrderCancelled(Queue orderCancelledQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(orderCancelledQueue).to(ecommerceExchange).with(RK_ORDER_CANCELLED);
    }

    @Bean
    public org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate(
            org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter) {
        org.springframework.amqp.rabbit.core.RabbitTemplate template =
                new org.springframework.amqp.rabbit.core.RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        // Ignore le header __TypeId__ pour éviter les erreurs de désérialisation
        // quand l'émetteur (panier-commande-service) utilise un package différent.
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
