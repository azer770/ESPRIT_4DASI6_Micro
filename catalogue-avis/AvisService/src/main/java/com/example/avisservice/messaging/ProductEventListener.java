package com.example.avisservice.messaging;

import com.example.avisservice.Repositories.AvisRepository;
import com.example.avisservice.Repositories.CommentaireRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductEventListener {
    private final AvisRepository avisRepository;
    private final CommentaireRepository commentaireRepository;

    // A1 : produit supprimé dans le Catalogue
    @RabbitListener(queues = RabbitConfig.PRODUCT_DELETED_QUEUE)
    public void onProductDeleted(String idProduit) {
        avisRepository.deleteByProduitId(idProduit);
        commentaireRepository.deleteByProduitId(idProduit);
        log.info("Avis et commentaires supprimés pour le produit {}", idProduit);
    }
}
