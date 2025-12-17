package com.example.missionentreprise.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;

public class DossierMedicalDto {

    private Long id;

    private String antecedents;

    @NotBlank(message = "Le groupe sanguin est obligatoire")
    private String groupeSanguin;

    private String allergies;

    private String medicaments;

    @NotBlank(message = "La date du dernier certificat est obligatoire")
    private String dateDernierCertificat;

    @NotBlank(message = "La date de validité du certificat est obligatoire")
    private String validiteCertificat;

    private String inaptitudes;

    @NotBlank(message = "Le contact d'urgence est obligatoire")
    @Pattern(regexp = "^[0-9+\\-\\s()]+$", message = "Le contact d'urgence doit être un numéro de téléphone valide")
    private String contactUrgence;

    @NotNull(message = "L'ID du nageur est obligatoire")
    private Long nageurId;

    @NotNull(message = "Le poids est obligatoire")
    @DecimalMin(value = "20.0", message = "Le poids doit être d'au moins 20 kg")
    @DecimalMax(value = "200.0", message = "Le poids ne peut pas dépasser 200 kg")
    private Float poids;

    @NotNull(message = "La taille est obligatoire")
    @DecimalMin(value = "100.0", message = "La taille doit être d'au moins 100 cm")
    @DecimalMax(value = "250.0", message = "La taille ne peut pas dépasser 250 cm")
    private Float taille;

    // Constructors
    public DossierMedicalDto() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAntecedents() {
        return antecedents;
    }

    public void setAntecedents(String antecedents) {
        this.antecedents = antecedents;
    }

    public String getGroupeSanguin() {
        return groupeSanguin;
    }

    public void setGroupeSanguin(String groupeSanguin) {
        this.groupeSanguin = groupeSanguin;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getMedicaments() {
        return medicaments;
    }

    public void setMedicaments(String medicaments) {
        this.medicaments = medicaments;
    }

    public String getDateDernierCertificat() {
        return dateDernierCertificat;
    }

    public void setDateDernierCertificat(String dateDernierCertificat) {
        this.dateDernierCertificat = dateDernierCertificat;
    }

    public String getValiditeCertificat() {
        return validiteCertificat;
    }

    public void setValiditeCertificat(String validiteCertificat) {
        this.validiteCertificat = validiteCertificat;
    }

    public String getInaptitudes() {
        return inaptitudes;
    }

    public void setInaptitudes(String inaptitudes) {
        this.inaptitudes = inaptitudes;
    }

    public String getContactUrgence() {
        return contactUrgence;
    }

    public void setContactUrgence(String contactUrgence) {
        this.contactUrgence = contactUrgence;
    }

    public Long getNageurId() {
        return nageurId;
    }

    public void setNageurId(Long nageurId) {
        this.nageurId = nageurId;
    }

    public Float getPoids() {
        return poids;
    }

    public void setPoids(Float poids) {
        this.poids = poids;
    }

    public Float getTaille() {
        return taille;
    }

    public void setTaille(Float taille) {
        this.taille = taille;
    }
}
