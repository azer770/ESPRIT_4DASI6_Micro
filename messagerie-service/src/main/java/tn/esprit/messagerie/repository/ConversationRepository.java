package tn.esprit.messagerie.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.messagerie.entity.Conversation;

import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByTicketId(Long ticketId);

    boolean existsByTicketId(Long ticketId);
}
