package com.example.catalogueavis.Service;

import com.example.catalogueavis.Entities.*;
import com.example.catalogueavis.Repositories.*;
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
    private final ProduitRepository produitRepository;

    @Override
    public Avis addAvisToProduit(Avis avis, String idProduit) {
        if (!produitRepository.existsById(idProduit)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + idProduit);
        }
        if (avis.getNote() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La note est obligatoire (UN..CINQ)");
        }
        avis.setIdAvis(null);
        avis.setProduitId(idProduit);
        avis.setDateAvis(LocalDateTime.now());
        return avisRepository.save(avis);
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
        return avis;
    }
}
