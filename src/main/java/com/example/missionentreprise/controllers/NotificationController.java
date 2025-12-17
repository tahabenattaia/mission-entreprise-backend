package com.example.missionentreprise.controllers;

import com.example.missionentreprise.dtos.NotificationDto;
import com.example.missionentreprise.Services.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:4200")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<NotificationDto>> getNotificationsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<NotificationDto> notifications = notificationService.getNotificationsByUser(userId, page, size);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping
    public ResponseEntity<Page<NotificationDto>> getNotifications(Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId != null) {
            Page<NotificationDto> notifications = notificationService.getNotificationsByUser(userId, 0, 10);
            return ResponseEntity.ok(notifications);
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<List<NotificationDto>> getUnreadNotifications(@PathVariable Long userId) {
        List<NotificationDto> notifications = notificationService.getUnreadNotifications(userId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread")
    public ResponseEntity<List<NotificationDto>> getUnreadNotifications(Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId != null) {
            List<NotificationDto> notifications = notificationService.getUnreadNotifications(userId);
            return ResponseEntity.ok(notifications);
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/user/{userId}/unread/count")
    public ResponseEntity<Long> getUnreadCount(@PathVariable Long userId) {
        Long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadCount(Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId != null) {
            Long count = notificationService.getUnreadCount(userId);
            return ResponseEntity.ok(count);
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long notificationId,
            @RequestParam Long userId) {

        notificationService.markAsRead(notificationId, userId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId != null) {
            notificationService.markAsRead(id, userId);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<Void> markAllAsRead(@PathVariable Long userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId != null) {
            notificationService.markAllAsRead(userId);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }

    private Long getUserId(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            // Récupérer l'ID utilisateur depuis l'authentification
            // Cette implémentation dépend de votre système d'authentification
            return 1L; // Remplacer par la vraie logique
        }
        return null;
    }
}
