package tn.esprit.messagerie.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.messagerie.entity.ProcessedEvent;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String> {
}
