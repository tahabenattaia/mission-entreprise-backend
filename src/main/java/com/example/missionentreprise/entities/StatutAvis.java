package com.example.missionentreprise.entities;

public enum StatutAvis {
    NOUVEAU("Nouveau"),
    LU("Lu"),
    ARCHIVE("Archivé");

    private final String libelle;

    StatutAvis(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
