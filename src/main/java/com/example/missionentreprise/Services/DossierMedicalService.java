package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.DossierMedicalDto;
import com.example.missionentreprise.entities.DossierMedical;
import com.example.missionentreprise.entities.Nageur;
import com.example.missionentreprise.repositories.DossierMedicalRepository;
import com.example.missionentreprise.repositories.NageurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
@Transactional
public class DossierMedicalService {

    @Autowired
    private DossierMedicalRepository dossierMedicalRepository;

    @Autowired
    private NageurRepository nageurRepository;

    public DossierMedicalDto getDossierMedicalByNageurId(Long nageurId) {
        Optional<DossierMedical> dossier = dossierMedicalRepository.findByNageurId(nageurId);
        return dossier.map(this::convertToDto).orElse(null);
    }

    public DossierMedicalDto createDossierMedical(DossierMedicalDto dossierMedicalDto) {
        // Vérifier que le nageur existe
        Optional<Nageur> nageur = nageurRepository.findById(dossierMedicalDto.getNageurId());
        if (!nageur.isPresent()) {
            throw new RuntimeException("Nageur non trouvé avec l'ID: " + dossierMedicalDto.getNageurId());
        }

        // Vérifier qu'il n'existe pas déjà un dossier médical pour ce nageur
        Optional<DossierMedical> existingDossier = dossierMedicalRepository.findByNageurId(dossierMedicalDto.getNageurId());
        if (existingDossier.isPresent()) {
            throw new RuntimeException("Un dossier médical existe déjà pour ce nageur");
        }

        DossierMedical dossierMedical = convertToEntity(dossierMedicalDto);
        dossierMedical.setNageur(nageur.get());

        DossierMedical savedDossier = dossierMedicalRepository.save(dossierMedical);
        return convertToDto(savedDossier);
    }

    public DossierMedicalDto updateDossierMedical(Long id, DossierMedicalDto dossierMedicalDto) {
        Optional<DossierMedical> existingDossier = dossierMedicalRepository.findById(id);
        if (!existingDossier.isPresent()) {
            return null;
        }

        DossierMedical dossierMedical = existingDossier.get();
        updateEntityFromDto(dossierMedical, dossierMedicalDto);

        DossierMedical savedDossier = dossierMedicalRepository.save(dossierMedical);
        return convertToDto(savedDossier);
    }

    public boolean deleteDossierMedical(Long id) {
        if (dossierMedicalRepository.existsById(id)) {
            dossierMedicalRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean isCertificatValide(Long dossierMedicalId) {
        Optional<DossierMedical> dossier = dossierMedicalRepository.findById(dossierMedicalId);
        if (!dossier.isPresent() || dossier.get().getValiditeCertificat() == null) {
            return false;
        }

        Date dateValidite = dossier.get().getValiditeCertificat();
        Date dateActuelle = new Date();
        return dateValidite.after(dateActuelle);
    }

    // Nouvelle méthode pour calculer l'IMC
    public double calculateIMC(float poids, float taille) {
        if (poids <= 0 || taille <= 0) {
            return 0;
        }
        // Convertir la taille en mètres si elle est en cm
        float tailleEnMetres = taille > 3 ? taille / 100 : taille;
        return Math.round((poids / (tailleEnMetres * tailleEnMetres)) * 100.0) / 100.0;
    }

    private DossierMedicalDto convertToDto(DossierMedical dossierMedical) {
        DossierMedicalDto dto = new DossierMedicalDto();
        dto.setId(dossierMedical.getId());
        dto.setAntecedents(dossierMedical.getAntecedents());
        dto.setGroupeSanguin(dossierMedical.getGroupeSanguin());
        dto.setAllergies(dossierMedical.getAllergies());
        dto.setMedicaments(dossierMedical.getMedicaments());
        dto.setDateDernierCertificat(dossierMedical.getDateDernierCertificat() != null ?
                dossierMedical.getDateDernierCertificat().toString() : null);
        dto.setValiditeCertificat(dossierMedical.getValiditeCertificat() != null ?
                dossierMedical.getValiditeCertificat().toString() : null);
        dto.setInaptitudes(dossierMedical.getInaptitudes());
        dto.setContactUrgence(dossierMedical.getContactUrgence());
        dto.setPoids(dossierMedical.getPoids());
        dto.setTaille(dossierMedical.getTaille());
        dto.setNageurId(dossierMedical.getNageur() != null ? dossierMedical.getNageur().getId() : null);
        return dto;
    }

    private DossierMedical convertToEntity(DossierMedicalDto dto) {
        DossierMedical dossierMedical = new DossierMedical();
        updateEntityFromDto(dossierMedical, dto);
        return dossierMedical;
    }

    private void updateEntityFromDto(DossierMedical dossierMedical, DossierMedicalDto dto) {
        dossierMedical.setAntecedents(dto.getAntecedents());
        dossierMedical.setGroupeSanguin(dto.getGroupeSanguin());
        dossierMedical.setAllergies(dto.getAllergies());
        dossierMedical.setMedicaments(dto.getMedicaments());

        try {
            if (dto.getDateDernierCertificat() != null && !dto.getDateDernierCertificat().isEmpty()) {
                dossierMedical.setDateDernierCertificat(java.sql.Date.valueOf(dto.getDateDernierCertificat()));
            }
            if (dto.getValiditeCertificat() != null && !dto.getValiditeCertificat().isEmpty()) {
                dossierMedical.setValiditeCertificat(java.sql.Date.valueOf(dto.getValiditeCertificat()));
            }
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Format de date invalide", e);
        }

        dossierMedical.setInaptitudes(dto.getInaptitudes());
        dossierMedical.setContactUrgence(dto.getContactUrgence());
        dossierMedical.setPoids(dto.getPoids());
        dossierMedical.setTaille(dto.getTaille());
    }
}
