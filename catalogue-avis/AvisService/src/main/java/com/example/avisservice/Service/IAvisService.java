package com.example.avisservice.Service;

import com.example.avisservice.Entities.Avis;

import java.util.List;

public interface IAvisService {
    Avis addAvisToProduit(Avis avis, String idProduit);
    List<Avis> getAvisByProduit(String idProduit);
    Double getMoyenneNotes(String idProduit);
    Avis deleteAvis(String idAvis);
}
