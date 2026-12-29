package com.example.avisservice.Service;

import com.example.avisservice.Entities.*;
import com.example.avisservice.Repositories.*;
import com.example.avisservice.messaging.ReviewEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class AvisServiceImplementation implements IAvisService {
    private final AvisRepository avisRepository;
    private final VerificationProduit verificationProduit;
    private final ReviewEventPublisher reviewEventPublisher;

    @Override
    public Avis addAvisToProduit(Avis avis, String idProduit) {
        verificationProduit.verifierExistence(idProduit);   // S1
        if (avis.getNote() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La note est obligatoire (UN..CINQ)");
        }
        avis.setIdAvis(null);
        avis.setProduitId(idProduit);
        avis.setDateAvis(LocalDateTime.now());
        Avis enregistre = avisRepository.save(avis);
        publierStatistiques(idProduit);   // A2
        return enregistre;
    }

    @Override
    public List<Avis> getAvisByProduit(String idProduit) {
        return avisRepository.findByProduitId(idProduit);
    }

    @Override
    public Double getMoyenneNotes(String idProduit) {
        return avisRepository.findByProduitId(idProduit).stream()
                .mapToInt(a -> a.getNote().getValeur())
                .average()
                .orElse(0.0);
    }

    @Override
    public Avis deleteAvis(String idAvis) {
        Avis avis = avisRepository.findById(idAvis)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avis introuvable : " + idAvis));
        avisRepository.deleteById(idAvis);
        publierStatistiques(avis.getProduitId());   // A2
        return avis;
    }

    private void publierStatistiques(String idProduit) {
        reviewEventPublisher.reviewChanged(idProduit, getMoyenneNotes(idProduit),
                avisRepository.findByProduitId(idProduit).size());
    }
}
