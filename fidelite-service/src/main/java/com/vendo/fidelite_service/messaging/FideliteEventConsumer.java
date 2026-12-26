package com.vendo.fidelite_service.messaging;

import com.vendo.fidelite_service.config.RabbitMQConfig;
import com.vendo.fidelite_service.loyaltyaccount.LoyaltyAccount;
import com.vendo.fidelite_service.loyaltyaccount.LoyaltyAccountRepository;
import com.vendo.fidelite_service.loyaltylevel.LoyaltyLevel;
import com.vendo.fidelite_service.loyaltylevel.LoyaltyLevelRepository;
import com.vendo.fidelite_service.pointstransaction.PointsTransaction;
import com.vendo.fidelite_service.pointstransaction.PointsTransactionRepository;
import com.vendo.fidelite_service.pointstransaction.TransactionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class FideliteEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(FideliteEventConsumer.class);

    // Un point est accordé par unité monétaire de la commande (TND dans Vendo).
    private static final int POINTS_PAR_UNITE_MONETAIRE = 1;
    // Points bonus pour une livraison confirmée
    private static final int POINTS_BONUS_LIVRAISON = 50;

    private final LoyaltyAccountRepository accountRepository;
    private final LoyaltyLevelRepository levelRepository;
    private final PointsTransactionRepository transactionRepository;

    public FideliteEventConsumer(LoyaltyAccountRepository accountRepository,
                                  LoyaltyLevelRepository levelRepository,
                                  PointsTransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.levelRepository = levelRepository;
        this.transactionRepository = transactionRepository;
    }

    // -------------------------------------------------------
    // Écoute la queue des commandes (confirmée + annulée)
    // -------------------------------------------------------
    @RabbitListener(queues = RabbitMQConfig.QUEUE_FIDELITE_COMMANDE)
    @Transactional
    public void handleCommandeEvent(CommandeEvent event) {
        log.info("[RabbitMQ] Événement commande reçu : {} pour customer {}",
                event.statut(), event.customerId());

        if ("CONFIRMEE".equalsIgnoreCase(event.statut())) {
            // Calcul des points : 1 point par TND dépensé.
            int points = calculerPoints(event.montantTotal());
            String description = "Points gagnés pour commande " + event.commandeId();
            if (transactionRepository.existsByOrderIdAndDescription(event.commandeId(), description)) return;
            LoyaltyAccount account = getOrCreateAccount(event.customerId());
            enregistrerTransaction(
                    account,
                    TransactionType.EARN,
                    points,
                    event.commandeId(),
                    description
            );
            log.info("[RabbitMQ] EARN {} points pour customer {}", points, event.customerId());

        } else if ("ANNULEE".equalsIgnoreCase(event.statut())) {
            int points = calculerPoints(event.montantTotal());
            String earnedDescription = "Points gagnés pour commande " + event.commandeId();
            String cancelledDescription = "Points annulés pour commande " + event.commandeId();
            if (!transactionRepository.existsByOrderIdAndDescription(event.commandeId(), earnedDescription)
                    || transactionRepository.existsByOrderIdAndDescription(event.commandeId(), cancelledDescription)) return;
            LoyaltyAccount account = accountRepository.findByCustomerId(event.customerId()).orElse(null);
            if (account == null) return;
            enregistrerTransaction(
                    account,
                    TransactionType.CANCEL,
                    points,
                    event.commandeId(),
                    cancelledDescription
            );
            log.info("[RabbitMQ] CANCEL {} points pour customer {}", points, event.customerId());
        }
    }

    // -------------------------------------------------------
    // Écoute la queue des livraisons confirmées
    // -------------------------------------------------------
    @RabbitListener(queues = RabbitMQConfig.QUEUE_FIDELITE_LIVRAISON)
    @Transactional
    public void handleLivraisonEvent(LivraisonEvent event) {
        if (event.statut() == null || !"LIVREE".equalsIgnoreCase(event.statut())) return;
        String orderId = String.valueOf(event.orderId());
        String description = "Points bonus livraison confirmée pour commande " + orderId;
        if (transactionRepository.existsByOrderIdAndDescription(orderId, description)) return;
        log.info("[RabbitMQ] Livraison confirmée pour customer {}", event.userId());

        LoyaltyAccount account = getOrCreateAccount(event.userId());
        enregistrerTransaction(
                account,
                TransactionType.EARN,
                POINTS_BONUS_LIVRAISON,
                orderId,
                description
        );
        log.info("[RabbitMQ] EARN {} points bonus livraison pour customer {}",
                POINTS_BONUS_LIVRAISON, event.userId());
    }

    // -------------------------------------------------------
    // Méthodes privées utilitaires
    // -------------------------------------------------------

    /**
     * Récupère le compte fidélité du client, ou en crée un si inexistant.
     * Utile quand un client passe commande sans avoir encore de compte fidélité.
     */
    private LoyaltyAccount getOrCreateAccount(Long customerId) {
        return accountRepository.findByCustomerId(customerId).orElseGet(() -> {
            log.info("[RabbitMQ] Création automatique d'un compte fidélité pour customer {}", customerId);
            LoyaltyAccount newAccount = new LoyaltyAccount();
            newAccount.setCustomerId(customerId);
            newAccount.setTotalPoints(0);
            newAccount.setLevel(null);
            return accountRepository.save(newAccount);
        });
    }

    /**
     * Enregistre la transaction et met à jour le total + niveau du compte.
     */
    private void enregistrerTransaction(LoyaltyAccount account,
                                         TransactionType type,
                                         int points,
                                         String orderId,
                                         String description) {
        // Mise à jour des points
        int current = account.getTotalPoints();
        int updated = switch (type) {
            case EARN -> current + points;
            case REDEEM, CANCEL -> Math.max(0, current - points);
        };
        account.setTotalPoints(updated);

        // Mise à jour du niveau
        levelRepository.findByPoints(updated).ifPresent(account::setLevel);
        accountRepository.save(account);

        // Enregistrement de la transaction
        PointsTransaction tx = new PointsTransaction();
        tx.setType(type);
        tx.setPoints(points);
        tx.setOrderId(orderId);
        tx.setDescription(description);
        tx.setAccount(account);
        transactionRepository.save(tx);
    }

    /**
     * Calcule les points gagnés selon le montant total de la commande.
     * 1 point par TND (arrondi à l'entier inférieur).
     */
    private int calculerPoints(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) return 0;
        return montant.intValue() * POINTS_PAR_UNITE_MONETAIRE;
    }
}
