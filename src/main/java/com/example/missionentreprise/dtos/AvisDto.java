package com.example.missionentreprise.dtos;

import com.example.missionentreprise.entities.StatutAvis;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class AvisDto {

    private Long id;

    @NotBlank(message = "Le contenu de l'avis ne peut pas être vide")
    @Size(min = 10, max = 1000, message = "L'avis doit contenir entre 10 et 1000 caractères")
    private String contenu;

    private LocalDateTime dateCreation;
    private StatutAvis statut;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime dateLecture;
    private LocalDateTime dateArchivage;

    // Constructeurs
    public AvisDto() {}

    public AvisDto(String contenu) {
        this.contenu = contenu;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public StatutAvis getStatut() {
        return statut;
    }

    public void setStatut(StatutAvis statut) {
        this.statut = statut;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public LocalDateTime getDateLecture() {
        return dateLecture;
    }

    public void setDateLecture(LocalDateTime dateLecture) {
        this.dateLecture = dateLecture;
    }

    public LocalDateTime getDateArchivage() {
        return dateArchivage;
    }

    public void setDateArchivage(LocalDateTime dateArchivage) {
        this.dateArchivage = dateArchivage;
    }
}
