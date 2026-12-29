package tn.esprit.messagerie.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tn.esprit.messagerie.dto.MessageRequest;
import tn.esprit.messagerie.dto.MessageResponse;
import tn.esprit.messagerie.entity.ReclamationNotification;
import tn.esprit.messagerie.repository.ReclamationNotificationRepository;
import tn.esprit.messagerie.security.AuthenticatedUser;
import tn.esprit.messagerie.service.MessageService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final ReclamationNotificationRepository notifications;

    @GetMapping("/messages/notifications")
    public Page<ReclamationNotification> getNotifications(
            @PageableDefault(size = 50) Pageable pageable,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return notifications.findByCustomerIdOrderByOccurredAtDesc(currentUser.userId(), pageable);
    }

    @PostMapping("/conversations/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse sendMessage(
            @PathVariable Long id,
            @Valid @RequestBody MessageRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return messageService.sendMessage(id, request, currentUser);
    }

    @GetMapping("/conversations/{id}/messages")
    public Page<MessageResponse> getMessages(
            @PathVariable Long id,
            @PageableDefault(size = 50) Pageable pageable,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return messageService.getMessages(id, pageable, currentUser);
    }

    @PutMapping("/messages/{id}/read")
    public MessageResponse markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return messageService.markAsRead(id, currentUser);
    }
}
