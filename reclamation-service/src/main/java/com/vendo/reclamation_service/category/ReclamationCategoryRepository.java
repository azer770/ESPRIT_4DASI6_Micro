package com.vendo.reclamation_service.category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReclamationCategoryRepository extends JpaRepository<ReclamationCategory, Long> {

    boolean existsByNameIgnoreCase(String name);

    Optional<ReclamationCategory> findByNameIgnoreCase(String name);

    List<ReclamationCategory> findByActiveTrue();
}
