package com.example.catalogueservice.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    public void productDeleted(String idProduit) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.CATALOGUE_EXCHANGE, RabbitConfig.PRODUCT_DELETED_KEY, idProduit);
        } catch (AmqpException e) {
            log.warn("ProductDeleted non publié ({}) : {}", idProduit, e.getMessage());
        }
    }
}
