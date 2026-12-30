package com.vendo.reclamation_service.reply;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReclamationReplyRepository extends JpaRepository<ReclamationReply, Long> {

    List<ReclamationReply> findByReclamationIdOrderByCreatedAtAsc(Long reclamationId);

    void deleteByReclamationId(Long reclamationId);
}
