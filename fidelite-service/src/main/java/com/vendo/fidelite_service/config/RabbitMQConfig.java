package com.vendo.fidelite_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // -------------------------------------------------------
    // Noms des exchanges, queues et routing keys
    // -------------------------------------------------------
    public static final String EXCHANGE_COMMANDE   = "commande.exchange";
    public static final String EXCHANGE_LIVRAISON  = "livraison.exchange";

    public static final String QUEUE_FIDELITE_COMMANDE  = "fidelite.commande.queue";
    public static final String QUEUE_FIDELITE_LIVRAISON = "fidelite.livraison.queue";

    public static final String ROUTING_KEY_COMMANDE_CONFIRMEE  = "commande.confirmee";
    public static final String ROUTING_KEY_COMMANDE_ANNULEE    = "commande.annulee";
    public static final String ROUTING_KEY_LIVRAISON_CONFIRMEE = "livraison.confirmee";

    // -------------------------------------------------------
    // Exchanges (Topic : routage par motif)
    // -------------------------------------------------------
    @Bean
    public TopicExchange commandeExchange() {
        return new TopicExchange(EXCHANGE_COMMANDE, true, false);
    }

    @Bean
    public TopicExchange livraisonExchange() {
        return new TopicExchange(EXCHANGE_LIVRAISON, true, false);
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
                .to(commandeExchange())
                .with(ROUTING_KEY_COMMANDE_CONFIRMEE);
    }

    // commande.annulee → fidelite.commande.queue
    @Bean
    public Binding bindingCommandeAnnulee() {
        return BindingBuilder
                .bind(fideliteCommandeQueue())
                .to(commandeExchange())
                .with(ROUTING_KEY_COMMANDE_ANNULEE);
    }

    // livraison.confirmee → fidelite.livraison.queue
    @Bean
    public Binding bindingLivraisonConfirmee() {
        return BindingBuilder
                .bind(fideliteLivraisonQueue())
                .to(livraisonExchange())
                .with(ROUTING_KEY_LIVRAISON_CONFIRMEE);
    }

    // -------------------------------------------------------
    // Convertisseur JSON (sérialise/désérialise en JSON)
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
