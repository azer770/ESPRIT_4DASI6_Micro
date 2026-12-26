package com.vendo.reclamation_service.config;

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
public class RabbitMQConfig {

    // -------------------------------------------------------
    // Exchanges
    // -------------------------------------------------------
    public static final String EXCHANGE_RECLAMATION = "reclamation.exchange";
    public static final String EXCHANGE_COMMANDE    = "commande.exchange";
    public static final String EXCHANGE_LIVRAISON   = "livraison.exchange";
    public static final String EXCHANGE_SUPPORT     = "support.exchange";

    // -------------------------------------------------------
    // Queues
    // -------------------------------------------------------
    public static final String QUEUE_RECLAMATION_NOTIFICATION = "reclamation.notification.queue";
    public static final String QUEUE_RECLAMATION_COMMANDE     = "reclamation.commande.queue";
    public static final String QUEUE_RECLAMATION_LIVRAISON    = "reclamation.livraison.queue";

    // -------------------------------------------------------
    // Routing keys
    // -------------------------------------------------------
    public static final String ROUTING_KEY_RECLAMATION_CREATED        = "reclamation.created";
    public static final String ROUTING_KEY_RECLAMATION_STATUS_UPDATED = "reclamation.status-updated";
    public static final String ROUTING_KEY_RECLAMATION_RESOLVED       = "reclamation.resolved";

    public static final String ROUTING_KEY_COMMANDE_ANNULEE  = "commande.annulee";
    public static final String ROUTING_KEY_LIVRAISON_ECHOUEE = "livraison.echouee";
    public static final String ROUTING_KEY_TICKET_CREATED = "ticket.created";

    // -------------------------------------------------------
    // Topic Exchanges
    // -------------------------------------------------------
    @Bean
    public TopicExchange reclamationExchange() {
        return new TopicExchange(EXCHANGE_RECLAMATION, true, false);
    }

    @Bean
    public TopicExchange commandeExchange() {
        return new TopicExchange(EXCHANGE_COMMANDE, true, false);
    }

    @Bean
    public TopicExchange livraisonExchange() {
        return new TopicExchange(EXCHANGE_LIVRAISON, true, false);
    }

    @Bean
    public TopicExchange supportExchange() {
        return new TopicExchange(EXCHANGE_SUPPORT, true, false);
    }

    // -------------------------------------------------------
    // Queues (durables)
    // -------------------------------------------------------
    @Bean
    public Queue reclamationNotificationQueue() {
        return QueueBuilder.durable(QUEUE_RECLAMATION_NOTIFICATION).build();
    }

    @Bean
    public Queue reclamationCommandeQueue() {
        return QueueBuilder.durable(QUEUE_RECLAMATION_COMMANDE).build();
    }

    @Bean
    public Queue reclamationLivraisonQueue() {
        return QueueBuilder.durable(QUEUE_RECLAMATION_LIVRAISON).build();
    }

    // -------------------------------------------------------
    // Bindings
    // -------------------------------------------------------
    @Bean
    public Binding bindingReclamationNotifications() {
        return BindingBuilder
                .bind(reclamationNotificationQueue())
                .to(reclamationExchange())
                .with("reclamation.*");
    }

    @Bean
    public Binding bindingCommandeAnnulee() {
        return BindingBuilder
                .bind(reclamationCommandeQueue())
                .to(commandeExchange())
                .with(ROUTING_KEY_COMMANDE_ANNULEE);
    }

    @Bean
    public Binding bindingLivraisonEchouee() {
        return BindingBuilder
                .bind(reclamationLivraisonQueue())
                .to(livraisonExchange())
                .with(ROUTING_KEY_LIVRAISON_ECHOUEE);
    }

    // -------------------------------------------------------
    // Convertisseur JSON
    // -------------------------------------------------------
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
