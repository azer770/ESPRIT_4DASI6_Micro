package tn.esprit.messagerie.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MessageRequest(
    @NotBlank(message = "Le contenu du message ne peut pas être vide")
    @Size(max = 2000, message = "Le message ne doit pas dépasser 2000 caractères")
    String contenu
) {}
