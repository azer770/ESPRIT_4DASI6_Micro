package com.vendo.paniercommande.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
    public static final String RK_ORDER_CONFIRMED = "order.confirmed";
    public static final String RK_ORDER_CANCELLED_POINTS = "order.cancelled.points";
    public static final String RK_PAYMENT_SUCCEEDED = "payment.succeeded";
    public static final String RK_PAYMENT_FAILED = "payment.failed";
    public static final String RK_DELIVERY_STATUS = "delivery.status.changed";

    public static final String Q_PAYMENT_SUCCEEDED = "panier.payment-succeeded";
    public static final String Q_PAYMENT_FAILED = "panier.payment-failed";
    public static final String Q_DELIVERY_STATUS = "panier.delivery-status-changed";

    @Bean
    public TopicExchange ecommerceExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue paymentSucceededQueue() {
        return QueueBuilder.durable(Q_PAYMENT_SUCCEEDED).build();
    }

    @Bean
    public Queue paymentFailedQueue() {
        return QueueBuilder.durable(Q_PAYMENT_FAILED).build();
    }

    @Bean
    public Queue deliveryStatusQueue() {
        return QueueBuilder.durable(Q_DELIVERY_STATUS).build();
    }

    @Bean
    public Binding bindPaymentSucceeded(Queue paymentSucceededQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(paymentSucceededQueue).to(ecommerceExchange).with(RK_PAYMENT_SUCCEEDED);
    }

    @Bean
    public Binding bindPaymentFailed(Queue paymentFailedQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(paymentFailedQueue).to(ecommerceExchange).with(RK_PAYMENT_FAILED);
    }

    @Bean
    public Binding bindDeliveryStatus(Queue deliveryStatusQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(deliveryStatusQueue).to(ecommerceExchange).with(RK_DELIVERY_STATUS);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}
