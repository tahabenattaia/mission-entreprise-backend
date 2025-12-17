
package com.example.missionentreprise.dtos;

import com.example.missionentreprise.entities.Niveau;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)

public class SeanceRequestDTO {
    private String titre;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")

    private LocalDateTime dateDebut;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")

    private LocalDateTime dateFin;
    private String description;
    private int capaciteMax;
    private boolean estAnnulee;
    private String club;
    private Long entraineurId;
    private Long bassinId;
    private Long groupeId;
    private Niveau niveau;
    private List<Integer> couloirsReserves;

}