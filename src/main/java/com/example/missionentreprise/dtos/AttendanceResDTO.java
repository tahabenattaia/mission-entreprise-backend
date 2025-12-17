package com.example.missionentreprise.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResDTO {
    private Long id;
    private Long nageurId;
    private Long seanceId;
    private Boolean isPresent;

    // 🆕 Détails de la séance
    private String seanceTitle;
    private LocalDateTime seanceDateDebut;
    private LocalDateTime seanceDateFin;
    private String seanceDescription;
    private String duration;

    // Constructeur pour compatibilité
    public AttendanceResDTO(Long id, Long nageurId, Long seanceId, Boolean isPresent) {
        this.id = id;
        this.nageurId = nageurId;
        this.seanceId = seanceId;
        this.isPresent = isPresent;
    }
}
