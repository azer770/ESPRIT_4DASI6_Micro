package com.example.catalogueservice.client;

import java.time.LocalDateTime;

public record CommentaireDTO(String idCommentaire, String contenu, LocalDateTime dateCommentaire, Long utilisateurId) {
}
