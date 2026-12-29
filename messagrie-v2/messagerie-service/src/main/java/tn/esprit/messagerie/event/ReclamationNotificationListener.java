package tn.esprit.messagerie.event;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.esprit.messagerie.entity.ReclamationNotification;
import tn.esprit.messagerie.repository.ReclamationNotificationRepository;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ReclamationNotificationListener {
    private final ReclamationNotificationRepository repository;

    public record ReclamationEvent(Long reclamationId, String reference, Long customerId, String orderId,
                                   String status, String priority, String eventType, LocalDateTime timestamp) {}

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "reclamation.notification.queue", durable = "true"),
            exchange = @Exchange(value = "reclamation.exchange", type = ExchangeTypes.TOPIC),
            key = "reclamation.*"))
    public void onNotification(ReclamationEvent event) {
        if (event.customerId() == null || event.reclamationId() == null
                || event.eventType() == null || event.timestamp() == null) {
            throw new IllegalArgumentException("Notification de réclamation incomplète");
        }
        repository.save(new ReclamationNotification(event.customerId(), event.reclamationId(),
                event.reference(), event.orderId(), event.status(), event.priority(),
                event.eventType(), event.timestamp()));
    }
}
