package tn.esprit.messagerie.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.messagerie.entity.Participant;

import java.util.List;

public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    List<Participant> findByUserId(Long userId);

    boolean existsByConversationIdAndUserId(Long conversationId, Long userId);
}
