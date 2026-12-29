package tn.esprit.messagerie.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "reclamation_notification", indexes =
        @Index(name = "idx_notification_customer_date", columnList = "customer_id,occurred_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReclamationNotification {
    @Id
    @JsonIgnore
    private String eventKey;
    private Long customerId;
    private Long reclamationId;
    private String reference;
    private String orderId;
    private String status;
    private String priority;
    private String eventType;
    private LocalDateTime occurredAt;

    public ReclamationNotification(Long customerId, Long reclamationId, String reference, String orderId,
                                   String status, String priority, String eventType, LocalDateTime occurredAt) {
        // La rediffusion du même événement conserve sa clé et ne crée pas de doublon.
        this.eventKey = reclamationId + ":" + eventType + ":" + occurredAt;
        this.customerId = customerId;
        this.reclamationId = reclamationId;
        this.reference = reference;
        this.orderId = orderId;
        this.status = status;
        this.priority = priority;
        this.eventType = eventType;
        this.occurredAt = occurredAt;
    }
}
