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
    public void handleCommandeEvent(CommandeEvent event) {
        log.info("[RabbitMQ] Événement commande reçu : {} pour commande {}", event.statut(), event.commandeId());

        if (!"ANNULEE".equalsIgnoreCase(event.statut()) || event.commandeId() == null) {
            return;
        }

        List<Reclamation> linked = reclamationRepository.findByOrderIdOrderByCreatedAtDesc(event.commandeId());
        for (Reclamation reclamation : linked) {
            if (reclamation.getStatus() == ReclamationStatus.CLOSED) {
                continue;
            }
            ReclamationReply note = new ReclamationReply();
            note.setReclamation(reclamation);
            note.setAuthorId("SYSTEM");
            note.setAuthorRole(AuthorRole.SYSTEM);
            note.setInternalNote(true);
            note.setMessage("La commande " + event.commandeId() + " a été annulée automatiquement (événement RabbitMQ).");
            replyRepository.save(note);
        }
    }

    /**
     * Écoute les échecs de livraison pour ouvrir automatiquement une réclamation prioritaire.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_RECLAMATION_LIVRAISON)
    @Transactional
    public void handleLivraisonEvent(LivraisonEvent event) {
        log.info("[RabbitMQ] Livraison échouée reçue : livraison {} pour customer {}",
                event.livraisonId(), event.customerId());

        if (event.livraisonId() != null && reclamationRepository.existsByLivraisonId(event.livraisonId())) {
            log.info("[RabbitMQ] Réclamation déjà créée pour livraison {}, événement ignoré.", event.livraisonId());
            return;
        }

        Reclamation reclamation = new Reclamation();
        reclamation.setCustomerId(event.customerId());
        reclamation.setOrderId(event.commandeId());
        reclamation.setLivraisonId(event.livraisonId());
        reclamation.setSubject("Échec de livraison — commande " + event.commandeId());
        String motif = (event.motif() != null && !event.motif().isBlank()) ? event.motif() : "Motif non précisé";
        reclamation.setDescription("Réclamation ouverte automatiquement suite à un échec de livraison ("
                + event.livraisonId() + "). Motif : " + motif);
        reclamation.setPriority(Priority.HIGH);
        reclamation.setStatus(ReclamationStatus.OPEN);

        Reclamation saved = reclamationRepository.save(reclamation);
        eventProducer.publishCreated(saved);
        log.info("[RabbitMQ] Réclamation {} créée automatiquement pour livraison {}",
                saved.getReference(), event.livraisonId());
    }
}
