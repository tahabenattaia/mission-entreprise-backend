package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.NotificationDto;
import com.example.missionentreprise.entities.Notification;
import com.example.missionentreprise.entities.TypeNotification;
import com.example.missionentreprise.entities.Utilisateur;
import com.example.missionentreprise.repositories.NotificationRepository;
import com.example.missionentreprise.repositories.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private EmailService emailService;

    public void createNotification(Long utilisateurId, Long expediteurId, String titre,
                                   String message, TypeNotification type, String lienAction,
                                   Long questionId, Long reponseId) {
        Optional<Utilisateur> utilisateurOpt = utilisateurRepository.findById(utilisateurId);
        Optional<Utilisateur> expediteurOpt = expediteurId != null ? utilisateurRepository.findById(expediteurId) : Optional.empty();

        if (utilisateurOpt.isPresent()) {
            Notification notification = new Notification();
            notification.setUtilisateur(utilisateurOpt.get());
            notification.setExpediteur(expediteurOpt.orElse(null));
            notification.setTitre(titre);
            notification.setMessage(message);
            notification.setType(type);
            notification.setLienAction(lienAction);
            notification.setQuestionId(questionId);
            notification.setReponseId(reponseId);

            notificationRepository.save(notification);

            // Envoyer email si nécessaire
            emailService.envoyerNotificationEmail(utilisateurOpt.get(), titre, message, lienAction);
        }
    }

    public Page<NotificationDto> getNotificationsByUser(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Notification> notifications = notificationRepository
                .findByUtilisateurIdOrderByDateCreationDesc(userId, pageable);
        return notifications.map(this::convertToDto);
    }

    public List<NotificationDto> getUnreadNotifications(Long userId) {
        List<Notification> notifications = notificationRepository
                .findByUtilisateurIdAndLueFalseOrderByDateCreationDesc(userId);
        return notifications.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUtilisateurId(userId);
    }

    public void markAsRead(Long notificationId, Long userId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
        if (notificationOpt.isPresent()) {
            Notification notification = notificationOpt.get();
            if (notification.getUtilisateur().getId().equals(userId)) {
                notification.setLue(true);
                notification.setDateLecture(LocalDateTime.now());
                notificationRepository.save(notification);
            }
        }
    }

    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUtilisateurId(userId);
    }

    private NotificationDto convertToDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setUtilisateurId(notification.getUtilisateur().getId());
        dto.setExpediteurId(notification.getExpediteur() != null ? notification.getExpediteur().getId() : null);
        dto.setExpediteurNom(notification.getExpediteur() != null ? notification.getExpediteur().getNom() : null);
        dto.setExpediteurPrenom(notification.getExpediteur() != null ? notification.getExpediteur().getPrenom() : null);
        dto.setTitre(notification.getTitre());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setLue(notification.getLue());
        dto.setDateCreation(notification.getDateCreation());
        dto.setDateLecture(notification.getDateLecture());
        dto.setLienAction(notification.getLienAction());
        dto.setQuestionId(notification.getQuestionId());
        dto.setReponseId(notification.getReponseId());
        return dto;
    }
}
