package com.example.avisservice.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String CATALOGUE_EXCHANGE = "catalogue.exchange";
    public static final String AVIS_EXCHANGE = "avis.exchange";
    public static final String PRODUCT_DELETED_KEY = "product.deleted";
    public static final String REVIEW_CHANGED_KEY = "review.changed";
    public static final String PRODUCT_DELETED_QUEUE = "avis.product-deleted.queue";

    @Bean
    TopicExchange avisExchange() {
        return new TopicExchange(AVIS_EXCHANGE);
    }

    @Bean
    TopicExchange catalogueExchange() {
        return new TopicExchange(CATALOGUE_EXCHANGE);
    }

    @Bean
    Queue productDeletedQueue() {
        return new Queue(PRODUCT_DELETED_QUEUE, true);
    }

    @Bean
    Binding productDeletedBinding() {
        return BindingBuilder.bind(productDeletedQueue()).to(catalogueExchange()).with(PRODUCT_DELETED_KEY);
    }
}
