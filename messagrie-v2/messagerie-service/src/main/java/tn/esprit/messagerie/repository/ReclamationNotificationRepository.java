package tn.esprit.messagerie.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.messagerie.entity.ReclamationNotification;

public interface ReclamationNotificationRepository extends JpaRepository<ReclamationNotification, String> {
    Page<ReclamationNotification> findByCustomerIdOrderByOccurredAtDesc(Long customerId, Pageable pageable);
}
