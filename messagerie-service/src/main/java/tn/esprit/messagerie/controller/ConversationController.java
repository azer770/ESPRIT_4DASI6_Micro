package tn.esprit.messagerie.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tn.esprit.messagerie.dto.ConversationRequest;
import tn.esprit.messagerie.dto.ConversationResponse;
import tn.esprit.messagerie.dto.ParticipantRequest;
import tn.esprit.messagerie.security.AuthenticatedUser;
import tn.esprit.messagerie.service.ConversationService;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConversationResponse createConversation(
            @Valid @RequestBody ConversationRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return conversationService.createConversation(request, currentUser);
    }

    @GetMapping
    public List<ConversationResponse> getMyConversations(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return conversationService.getMyConversations(currentUser);
    }

    @GetMapping("/{id}")
    public ConversationResponse getConversationById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return conversationService.getConversationById(id, currentUser);
    }

    @PostMapping("/{id}/participants")
    public ConversationResponse addParticipant(
            @PathVariable Long id,
            @Valid @RequestBody ParticipantRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return conversationService.addParticipant(id, request, currentUser);
    }

    @PutMapping("/{id}/deactivate")
    public ConversationResponse deactivateConversation(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return conversationService.deactivateConversation(id, currentUser);
    }
}
