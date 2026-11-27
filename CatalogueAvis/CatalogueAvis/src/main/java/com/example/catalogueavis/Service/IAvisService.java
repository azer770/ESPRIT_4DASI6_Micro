package com.example.catalogueavis.Service;

import com.example.catalogueavis.Entities.Avis;

import java.util.List;

public interface IAvisService {
    Avis addAvisToProduit(Avis avis, String idProduit);
    List<Avis> getAvisByProduit(String idProduit);
    Double getMoyenneNotes(String idProduit);
    Avis deleteAvis(String idAvis);
}
