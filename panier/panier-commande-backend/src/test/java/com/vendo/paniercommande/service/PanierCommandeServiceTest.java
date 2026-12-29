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
import com.vendo.paniercommande.messaging.CommandeEventPublisher;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PanierCommandeServiceTest {

    @Mock
    private PanierRepository panierRepository;

    @Mock
    private CommandeRepository commandeRepository;

    @Mock
    private ProduitClient produitClient;

    @Mock
    private CommandeEventPublisher commandeEventPublisher;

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
        when(produitClient.getProduit("prod-1"))
                .thenReturn(new ProduitDTO("prod-1", "Produit 1", BigDecimal.valueOf(25.5), 10, null));

        PanierDTO apresAjout = panierService.ajouterProduit(1L, new AjoutPanierRequest("prod-1", 2));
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
        lp.setProduitId("prod-2");
        lp.setQuantite(3);
        lp.setPrixUnitaire(20.0);
        panier.addLigne(lp);

        when(panierRepository.findByUserId(1L)).thenReturn(Optional.of(panier));
        when(panierRepository.save(any(Panier.class))).thenAnswer(inv -> inv.getArgument(0));
        when(produitClient.getProduit("prod-2"))
                .thenReturn(new ProduitDTO("prod-2", "Produit 2", BigDecimal.valueOf(20.0), 10, null));
        when(produitClient.ajouterStock("prod-2", -3, null))
                .thenReturn(new ProduitDTO("prod-2", "Produit 2", BigDecimal.valueOf(20.0), 7, null));
        when(commandeRepository.save(any(Commande.class))).thenAnswer(inv -> {
            Commande c = inv.getArgument(0);
            c.setId(50L);
            return c;
        });

        AdresseDTO adresse = new AdresseDTO(null, "12 rue de la Liberte", "Tunis", "1000", "20123456");
        CommandeDTO dto = commandeService.passerCommande(1L, new CommandeRequest(adresse, 10.0));

        verify(produitClient).ajouterStock("prod-2", -3, null);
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
