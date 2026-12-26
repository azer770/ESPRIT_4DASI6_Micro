package com.vendo.reclamation_service.reclamation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {

    Optional<Reclamation> findByReference(String reference);

    boolean existsByLivraisonId(String livraisonId);

    List<Reclamation> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Reclamation> findByOrderIdOrderByCreatedAtDesc(String orderId);

    List<Reclamation> findByStatusOrderByCreatedAtDesc(ReclamationStatus status);

    long countByStatus(ReclamationStatus status);

    long countByPriority(Priority priority);

    @Query("""
            SELECT r FROM Reclamation r
            WHERE (:status IS NULL OR r.status = :status)
              AND (:priority IS NULL OR r.priority = :priority)
              AND (:customerId IS NULL OR r.customerId = :customerId)
              AND (:categoryId IS NULL OR r.category.id = :categoryId)
              AND (:orderId IS NULL OR r.orderId = :orderId)
              AND (:keyword IS NULL
                   OR LOWER(r.subject) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(r.reference) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY r.createdAt DESC
            """)
    List<Reclamation> search(
            @Param("status") ReclamationStatus status,
            @Param("priority") Priority priority,
            @Param("customerId") Long customerId,
            @Param("categoryId") Long categoryId,
            @Param("orderId") String orderId,
            @Param("keyword") String keyword
    );
}
