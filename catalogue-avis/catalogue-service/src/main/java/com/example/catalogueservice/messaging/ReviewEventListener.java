package com.example.catalogueservice.messaging;

import com.example.catalogueservice.Entities.Produit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewEventListener {
    private final MongoTemplate mongoTemplate;

    // A2 : message produitId|moyenne|nombreAvis
    @RabbitListener(queues = RabbitConfig.REVIEW_CHANGED_QUEUE)
    public void onReviewChanged(String message) {
        String[] parts = message.split("\\|");
        if (parts.length != 3) {
            log.warn("Message ReviewChanged ignoré : {}", message);
            return;
        }
        // mise à jour ciblée : ne pas écraser le stock ou le prix modifiés en parallèle
        mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(parts[0])),
                new Update().set("noteMoyenne", Double.parseDouble(parts[1]))
                        .set("nombreAvis", Integer.parseInt(parts[2])),
                Produit.class);
    }
}
