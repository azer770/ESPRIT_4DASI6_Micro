package com.vendo.paniercommande.service;

import com.vendo.paniercommande.client.ProduitClient;
import com.vendo.paniercommande.client.ProduitDTO;
import com.vendo.paniercommande.dto.AdresseDTO;
import com.vendo.paniercommande.dto.AjoutPanierRequest;
import com.vendo.paniercommande.dto.CommandeDTO;
import com.vendo.paniercommande.dto.CommandeRequest;
import com.vendo.paniercommande.dto.PanierDTO;
import com.vendo.paniercommande.entity.Commande;
import com.vendo.paniercommande.entity.LignePanier;
import com.vendo.paniercommande.entity.Panier;
import com.vendo.paniercommande.entity.StatutCommande;
import com.vendo.paniercommande.repository.CommandeRepository;
import com.vendo.paniercommande.repository.PanierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PanierCommandeServiceTest {

    @Mock
    private PanierRepository panierRepository;

    @Mock
    private CommandeRepository commandeRepository;

    @Mock
    private ProduitClient produitClient;

    @InjectMocks
    private PanierService panierService;

    @InjectMocks
    private CommandeService commandeService;

    @Test
    void panierSupporteCouponEtDateMaj() {
        Panier panier = new Panier(1L);
        panier.setId(10L);
        when(panierRepository.findByUserId(1L)).thenReturn(Optional.of(panier));
        when(panierRepository.save(any(Panier.class))).thenAnswer(inv -> inv.getArgument(0));
        when(produitClient.getProduit(1L)).thenReturn(new ProduitDTO(1L, "Produit 1", BigDecimal.valueOf(25.5), 10));

        PanierDTO apresAjout = panierService.ajouterProduit(1L, new AjoutPanierRequest(1L, 2));
        assertEquals(51.0, apresAjout.getTotal(), 0.001);
        assertEquals(2, apresAjout.getNombreArticles());

        PanierDTO apresCoupon = panierService.appliquerCoupon(1L, "PROMO10");
        assertEquals("PROMO10", apresCoupon.getCodeCoupon());
        assertNotNull(apresCoupon.getDateMaj());
    }

    @Test
    void passerCommandeCreeAdresseRemiseEtStatutCreee() {
        Panier panier = new Panier(1L);
        panier.setCodeCoupon("PROMO10");
        LignePanier lp = new LignePanier();
        lp.setId(100L);
        lp.setProduitId(2L);
        lp.setQuantite(3);
        lp.setPrixUnitaire(20.0);
        panier.addLigne(lp);

        when(panierRepository.findByUserId(1L)).thenReturn(Optional.of(panier));
        when(panierRepository.save(any(Panier.class))).thenAnswer(inv -> inv.getArgument(0));
        when(commandeRepository.save(any(Commande.class))).thenAnswer(inv -> {
            Commande c = inv.getArgument(0);
            c.setId(50L);
            return c;
        });

        AdresseDTO adresse = new AdresseDTO(null, "12 rue de la Liberte", "Tunis", "1000", "20123456");
        CommandeDTO dto = commandeService.passerCommande(1L, new CommandeRequest(adresse, 10.0));

        assertEquals(50L, dto.getId());
        assertEquals(1L, dto.getUserId());
        assertEquals(StatutCommande.CREEE, dto.getStatut());
        assertEquals(10.0, dto.getRemise(), 0.001);
        assertEquals(50.0, dto.getMontantTotal(), 0.001);
        assertNotNull(dto.getAdresse());
        assertEquals("12 rue de la Liberte", dto.getAdresse().getRue());
        assertEquals("Tunis", dto.getAdresse().getVille());
        assertEquals("1000", dto.getAdresse().getCodePostal());
        assertEquals("20123456", dto.getAdresse().getTelephone());
        assertEquals(1, dto.getLignes().size());
        assertTrue(panier.getLignes().isEmpty());
        assertNull(panier.getCodeCoupon());
    }
}
