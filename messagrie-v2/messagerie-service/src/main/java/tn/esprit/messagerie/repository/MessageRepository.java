package tn.esprit.messagerie.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.messagerie.entity.Message;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversationIdOrderByDateEnvoiAsc(Long conversationId);

    Page<Message> findByConversationIdOrderByDateEnvoiAsc(Long conversationId, Pageable pageable);

    long countByConversationIdAndLuFalseAndSenderIdNot(Long conversationId, Long userId);
}
