package com.example.missionentreprise.dtos;

import com.example.missionentreprise.entities.Niveau;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NageurDetailsDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private Date dateNaissance;
    private Niveau niveau;
    private String licence;
    private String club;
    private DossierMedicalDTO dossierMedical;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DossierMedicalDTO {
        private Long id;
        private String antecedents;
        private String groupeSanguin;
        private String allergies;
        private String medicaments;
        private Date dateDernierCertificat;
        private Date validiteCertificat;
        private String inaptitudes;
        private String contactUrgence;
        private float poids;
        private float taille;
    }
}
