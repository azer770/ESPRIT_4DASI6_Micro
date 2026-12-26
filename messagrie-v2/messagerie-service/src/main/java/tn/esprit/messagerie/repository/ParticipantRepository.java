package tn.esprit.messagerie.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.messagerie.entity.Participant;

import java.util.List;

public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    List<Participant> findByUserId(Long userId);

    List<Participant> findByConversation_Id(Long conversationId);

    boolean existsByConversationIdAndUserId(Long conversationId, Long userId);
}
