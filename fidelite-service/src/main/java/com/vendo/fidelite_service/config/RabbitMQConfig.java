package com.vendo.fidelite_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vendo.fidelite_service.messaging.FideliteEventConsumer;
import com.vendo.fidelite_service.messaging.CommandeEvent;
import com.vendo.fidelite_service.messaging.LivraisonEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.core.MessageListener;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.boot.ApplicationRunner;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@Configuration
public class RabbitMQConfig {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQConfig.class);

    // -------------------------------------------------------
    // Noms des exchanges, queues et routing keys
    // -------------------------------------------------------
    public static final String EXCHANGE = "ecommerce.events";

    public static final String QUEUE_FIDELITE_COMMANDE  = "fidelite.commande.queue";
    public static final String QUEUE_FIDELITE_LIVRAISON = "fidelite.livraison.queue";

    public static final String ROUTING_KEY_COMMANDE_CONFIRMEE = "order.confirmed";
    public static final String ROUTING_KEY_COMMANDE_ANNULEE = "order.cancelled.points";
    public static final String ROUTING_KEY_LIVRAISON_STATUS = "delivery.status.changed";

    // -------------------------------------------------------
    // Exchanges (Topic : routage par motif)
    // -------------------------------------------------------
    @Bean
    public TopicExchange ecommerceEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    // -------------------------------------------------------
    // Queues (durables : survivent au redémarrage de RabbitMQ)
    // -------------------------------------------------------
    @Bean
    public Queue fideliteCommandeQueue() {
        return QueueBuilder.durable(QUEUE_FIDELITE_COMMANDE).build();
    }

    @Bean
    public Queue fideliteLivraisonQueue() {
        return QueueBuilder.durable(QUEUE_FIDELITE_LIVRAISON).build();
    }

    // -------------------------------------------------------
    // Bindings (Queue → Exchange via routing key)
    // -------------------------------------------------------

    // commande.confirmee → fidelite.commande.queue
    @Bean
    public Binding bindingCommandeConfirmee() {
        return BindingBuilder
                .bind(fideliteCommandeQueue())
                .to(ecommerceEventsExchange())
                .with(ROUTING_KEY_COMMANDE_CONFIRMEE);
    }

    // commande.annulee → fidelite.commande.queue
    @Bean
    public Binding bindingCommandeAnnulee() {
        return BindingBuilder
                .bind(fideliteCommandeQueue())
                .to(ecommerceEventsExchange())
                .with(ROUTING_KEY_COMMANDE_ANNULEE);
    }

    // livraison.confirmee → fidelite.livraison.queue
    @Bean
    public Binding bindingLivraisonStatus() {
        return BindingBuilder
                .bind(fideliteLivraisonQueue())
                .to(ecommerceEventsExchange())
                .with(ROUTING_KEY_LIVRAISON_STATUS);
    }

    // -------------------------------------------------------
    // Convertisseur JSON (sérialise/désérialise en JSON)
    // -------------------------------------------------------
    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    @Bean
    public AmqpAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public SimpleMessageListenerContainer commandeListenerContainer(
            ConnectionFactory connectionFactory, FideliteEventConsumer consumer, ObjectMapper objectMapper) {
        SimpleMessageListenerContainer container = listenerContainer(connectionFactory, QUEUE_FIDELITE_COMMANDE);
        container.setMessageListener(message -> {
            // Les producteurs publient des classes d'événement dans leurs propres packages.
            // Lire le JSON vers le DTO local sans résoudre le __TypeId__ du producteur.
            try {
                consumer.handleCommandeEvent(objectMapper.readValue(message.getBody(), CommandeEvent.class));
            } catch (IOException exception) {
                throw new IllegalArgumentException("Événement commande JSON invalide", exception);
            }
        });
        return container;
    }

    @Bean
    public SimpleMessageListenerContainer livraisonListenerContainer(
            ConnectionFactory connectionFactory, FideliteEventConsumer consumer, ObjectMapper objectMapper) {
        SimpleMessageListenerContainer container = listenerContainer(connectionFactory, QUEUE_FIDELITE_LIVRAISON);
        container.setMessageListener(message -> {
            // Le DTO livraison est indépendant du package utilisé par livraison-service.
            try {
                consumer.handleLivraisonEvent(objectMapper.readValue(message.getBody(), LivraisonEvent.class));
            } catch (IOException exception) {
                throw new IllegalArgumentException("Événement livraison JSON invalide", exception);
            }
        });
        return container;
    }

    private SimpleMessageListenerContainer listenerContainer(ConnectionFactory connectionFactory, String queue) {
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
        container.setQueueNames(queue);
        container.setMissingQueuesFatal(false);
        container.setAutoStartup(false);
        container.setErrorHandler(error -> log.error("Erreur listener RabbitMQ sur la file {}", queue, error));
        return container;
    }

    @Bean
    public ApplicationRunner declareRabbitTopology(AmqpAdmin rabbitAdmin,
                                                    SimpleMessageListenerContainer commandeListenerContainer,
                                                    SimpleMessageListenerContainer livraisonListenerContainer) {
        return args -> {
            TopicExchange exchange = new TopicExchange(EXCHANGE, true, false);
            Queue commandes = QueueBuilder.durable(QUEUE_FIDELITE_COMMANDE).build();
            Queue livraisons = QueueBuilder.durable(QUEUE_FIDELITE_LIVRAISON).build();
            rabbitAdmin.declareExchange(exchange);
            rabbitAdmin.declareQueue(commandes);
            rabbitAdmin.declareQueue(livraisons);
            rabbitAdmin.declareBinding(BindingBuilder.bind(commandes).to(exchange).with(ROUTING_KEY_COMMANDE_CONFIRMEE));
            rabbitAdmin.declareBinding(BindingBuilder.bind(commandes).to(exchange).with(ROUTING_KEY_COMMANDE_ANNULEE));
            rabbitAdmin.declareBinding(BindingBuilder.bind(livraisons).to(exchange).with(ROUTING_KEY_LIVRAISON_STATUS));
            commandeListenerContainer.start();
            livraisonListenerContainer.start();
            log.info("Listeners RabbitMQ démarrés : commandes={}, livraisons={}",
                    commandeListenerContainer.getActiveConsumerCount(),
                    livraisonListenerContainer.getActiveConsumerCount());
        };
    }
}
