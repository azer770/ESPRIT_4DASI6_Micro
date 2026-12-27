package tn.esprit.messagerie.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.esprit.messagerie.commun.TicketCreatedEvent;
import tn.esprit.messagerie.service.ConversationService;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketCreatedListener {

    private final ConversationService conversationService;

    @RabbitListener(queues = "${messagerie.rabbitmq.queue}")
    public void onTicketCreated(TicketCreatedEvent event) {
        log.info("Réception TicketCreated eventId={} ticketId={} userId={} agentId={}",
                event.eventId(), event.ticketId(), event.userId(), event.agentId());
        conversationService.createSupportConversationFromEvent(event);
    }
}
