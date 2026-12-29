package com.vendo.reclamation_service.messaging;

import com.vendo.reclamation_service.config.RabbitMQConfig;
import com.vendo.reclamation_service.reclamation.Priority;
import com.vendo.reclamation_service.reclamation.Reclamation;
import com.vendo.reclamation_service.reclamation.ReclamationRepository;
import com.vendo.reclamation_service.reclamation.ReclamationStatus;
import com.vendo.reclamation_service.reply.AuthorRole;
import com.vendo.reclamation_service.reply.ReclamationReply;
import com.vendo.reclamation_service.reply.ReclamationReplyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class ReclamationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ReclamationEventConsumer.class);

    private final ReclamationRepository reclamationRepository;
    private final ReclamationReplyRepository replyRepository;
    private final ReclamationEventProducer eventProducer;

    public ReclamationEventConsumer(ReclamationRepository reclamationRepository,
                                    ReclamationReplyRepository replyRepository,
                                    ReclamationEventProducer eventProducer) {
        this.reclamationRepository = reclamationRepository;
        this.replyRepository = replyRepository;
        this.eventProducer = eventProducer;
    }

    /**
     * Écoute les annulations de commande pour ajouter une note système sur les réclamations ouvertes liées.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_RECLAMATION_COMMANDE)
    @Transactional
    public void handleCommandeEvent(OrderCancelledEvent event) {
        log.info("[RabbitMQ] Événement commande annulée reçu pour commande {}", event.orderId());

        if (event.orderId() == null) {
            return;
        }

        String orderId = String.valueOf(event.orderId());
        List<Reclamation> linked = reclamationRepository.findByOrderIdOrderByCreatedAtDesc(orderId);
        for (Reclamation reclamation : linked) {
            if (reclamation.getStatus() == ReclamationStatus.CLOSED) {
                continue;
            }
            ReclamationReply note = new ReclamationReply();
            note.setReclamation(reclamation);
            note.setAuthorId("SYSTEM");
            note.setAuthorRole(AuthorRole.SYSTEM);
            note.setInternalNote(true);
            note.setMessage("La commande " + orderId + " a été annulée automatiquement (événement RabbitMQ).");
            replyRepository.save(note);
        }
    }

    /**
     * Écoute les échecs de livraison pour ouvrir automatiquement une réclamation prioritaire.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_RECLAMATION_LIVRAISON)
    @Transactional
    public void handleLivraisonEvent(DeliveryStatusChangedEvent event) {
        if (event.statut() == null || !"ECHEC".equalsIgnoreCase(event.statut())) return;
        if (event.orderId() == null || event.userId() == null) return;

        String deliveryId = event.deliveryId() == null
                ? String.valueOf(event.orderId()) : String.valueOf(event.deliveryId());
        String orderId = String.valueOf(event.orderId());
        log.info("[RabbitMQ] Échec de livraison reçu : livraison {} pour customer {}", deliveryId, event.userId());

        if (reclamationRepository.existsByLivraisonId(deliveryId)) {
            log.info("[RabbitMQ] Réclamation déjà créée pour livraison {}, événement ignoré.", deliveryId);
            return;
        }

        Reclamation reclamation = new Reclamation();
        reclamation.setCustomerId(event.userId());
        reclamation.setOrderId(orderId);
        reclamation.setLivraisonId(deliveryId);
        reclamation.setSubject("Échec de livraison — commande " + orderId);
        String motif = (event.commentaire() != null && !event.commentaire().isBlank())
                ? event.commentaire() : "Motif non précisé";
        reclamation.setDescription("Réclamation ouverte automatiquement suite à un échec de livraison ("
                + deliveryId + "). Motif : " + motif);
        reclamation.setPriority(Priority.HIGH);
        reclamation.setStatus(ReclamationStatus.OPEN);

        Reclamation saved = reclamationRepository.save(reclamation);
        eventProducer.publishCreated(saved);
        log.info("[RabbitMQ] Réclamation {} créée automatiquement pour livraison {}",
                saved.getReference(), deliveryId);
    }
}
