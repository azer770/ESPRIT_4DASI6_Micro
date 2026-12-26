package com.esprit.livraison.repository;

import com.esprit.livraison.entity.Transporteur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransporteurRepository extends JpaRepository<Transporteur, Long> {
}
