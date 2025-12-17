package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.NageurDTO;
import com.example.missionentreprise.dtos.NageurDetailsDTO;
import com.example.missionentreprise.dtos.NageurRequest;
import com.example.missionentreprise.entities.Groupe;
import com.example.missionentreprise.entities.Nageur;
import com.example.missionentreprise.entities.Niveau;
import com.example.missionentreprise.exceptions.ResourceNotFoundException;
import com.example.missionentreprise.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NageurServiceImpl implements NageurService {

    private final NageurRepository nageurRepository;
    private final GroupeRepository groupeRepository;
    private final AttendanceRepository attendanceRepository;
    private final DossierMedicalRepository dossierMedicalRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final NotificationRepository notificationRepository;

    @Autowired
    public NageurServiceImpl(NageurRepository nageurRepository,
                             GroupeRepository groupeRepository,
                             AttendanceRepository attendanceRepository,
                             DossierMedicalRepository dossierMedicalRepository,
                             VerificationTokenRepository verificationTokenRepository,
                             NotificationRepository notificationRepository) {
        this.nageurRepository = nageurRepository;
        this.groupeRepository = groupeRepository;
        this.attendanceRepository = attendanceRepository;
        this.dossierMedicalRepository = dossierMedicalRepository;
        this.verificationTokenRepository = verificationTokenRepository;
        this.notificationRepository = notificationRepository;
    }

    public Nageur getNageurByID(Long id) {
        Optional<Nageur> nageur = nageurRepository.findById(id);
        return nageur.orElse(null);
    }

    @Override
    public NageurDetailsDTO getNageurWithMedicalRecord(Long id) {
        Optional<Nageur> nageurOpt = nageurRepository.findById(id);
        if (nageurOpt.isPresent()) {
            Nageur nageur = nageurOpt.get();
            NageurDetailsDTO dto = new NageurDetailsDTO();

            // Mapper les données du nageur
            dto.setId(nageur.getId());
            dto.setNom(nageur.getNom());
            dto.setPrenom(nageur.getPrenom());
            dto.setEmail(nageur.getEmail());
            dto.setTelephone(nageur.getTelephone());
            dto.setDateNaissance(nageur.getDateNaissance());
            dto.setNiveau(nageur.getNiveau());
            dto.setLicence(nageur.getLicence());
            dto.setClub(nageur.getClub());

            // Mapper le dossier médical si il existe
            if (nageur.getDossierMedical() != null) {
                NageurDetailsDTO.DossierMedicalDTO dossierDTO = new NageurDetailsDTO.DossierMedicalDTO();
                dossierDTO.setId(nageur.getDossierMedical().getId());
                dossierDTO.setAntecedents(nageur.getDossierMedical().getAntecedents());
                dossierDTO.setGroupeSanguin(nageur.getDossierMedical().getGroupeSanguin());
                dossierDTO.setAllergies(nageur.getDossierMedical().getAllergies());
                dossierDTO.setMedicaments(nageur.getDossierMedical().getMedicaments());
                dossierDTO.setDateDernierCertificat(nageur.getDossierMedical().getDateDernierCertificat());
                dossierDTO.setValiditeCertificat(nageur.getDossierMedical().getValiditeCertificat());
                dossierDTO.setInaptitudes(nageur.getDossierMedical().getInaptitudes());
                dossierDTO.setContactUrgence(nageur.getDossierMedical().getContactUrgence());
                dossierDTO.setPoids(nageur.getDossierMedical().getPoids());
                dossierDTO.setTaille(nageur.getDossierMedical().getTaille());

                dto.setDossierMedical(dossierDTO);
            }

            return dto;
        }
        return null;
    }

    @Override
    public List<NageurDTO> getAllNageurs() {
        return nageurRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public NageurDTO getNageurById(Long id) {
        Nageur nageur = nageurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nageur not found with id: " + id));
        return convertToDTO(nageur);
    }

    @Override
    @Transactional
    public NageurDTO createNageur(NageurRequest nageurRequest) {
        Nageur nageur = convertToEntity(nageurRequest);

        if (nageurRequest.getGroupeId() != null) {
            Groupe groupe = groupeRepository.findById(nageurRequest.getGroupeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Groupe not found with id: " + nageurRequest.getGroupeId()));
            nageur.setGroupe(groupe);
        }

        Nageur savedNageur = nageurRepository.save(nageur);
        return convertToDTO(savedNageur);
    }

    @Override
    @Transactional
    public NageurDTO updateNageur(Long id, NageurRequest nageurRequest) {
        Nageur existingNageur = nageurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nageur not found with id: " + id));

        if (nageurRequest.getNom() != null) {
            existingNageur.setNom(nageurRequest.getNom());
        }
        if (nageurRequest.getPrenom() != null) {
            existingNageur.setPrenom(nageurRequest.getPrenom());
        }
        if (nageurRequest.getEmail() != null) {
            existingNageur.setEmail(nageurRequest.getEmail());
        }
        if (nageurRequest.getMotDePasse() != null) {
            existingNageur.setMotDePasse(nageurRequest.getMotDePasse());
        }
        if (nageurRequest.getNiveau() != null) {
            existingNageur.setNiveau(nageurRequest.getNiveau());
        }
        if (nageurRequest.getDateNaissance() != null) {
            existingNageur.setDateNaissance((Date) nageurRequest.getDateNaissance());
        }
        if (nageurRequest.getClub() != null) {
            existingNageur.setClub(nageurRequest.getClub());
        }
        if (nageurRequest.getSexe() != null) {
            existingNageur.setSexe(nageurRequest.getSexe());
        }
        if (nageurRequest.getLicence() != null) {
            existingNageur.setLicence(nageurRequest.getLicence());
        }

        if (nageurRequest.getGroupeId() != null) {
            Groupe groupe = groupeRepository.findById(nageurRequest.getGroupeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Groupe not found with id: " + nageurRequest.getGroupeId()));
            existingNageur.setGroupe(groupe);
        }

        Nageur updatedNageur = nageurRepository.save(existingNageur);
        return convertToDTO(updatedNageur);
    }

    @Override
    @Transactional
    public void deleteNageur(Long id) {
        if (!nageurRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nageur not found with id: " + id);
        }

        System.out.println("=== SUPPRESSION NAGEUR ID: " + id + " ===");

        try {
            // 1. Supprimer les notifications liées au nageur (requêtes natives)
            System.out.println("Suppression des notifications...");
            notificationRepository.deleteByUtilisateurIdNative(id);
            notificationRepository.deleteByExpediteurIdNative(id);

            // 2. Supprimer les attendances du nageur
            System.out.println("Suppression des attendances...");
            attendanceRepository.deleteByNageurIdNative(id);

            // 3. Supprimer le dossier médical
            System.out.println("Suppression du dossier médical...");
            dossierMedicalRepository.deleteByNageurIdNative(id);

            // 4. Supprimer les tokens de vérification
            System.out.println("Suppression des tokens de vérification...");
            verificationTokenRepository.deleteByUtilisateurIdNative(id);

            // 5. Supprimer le nageur directement (requête native)
            System.out.println("Suppression du nageur...");
            nageurRepository.deleteByIdNative(id);

            System.out.println("✅ Suppression réussie du nageur ID: " + id);

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la suppression du nageur ID: " + id);
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la suppression du nageur: " + e.getMessage());
        }
    }

    @Override
    public List<NageurDTO> getNageursByGroupeId(Long groupeId) {
        return nageurRepository.findByGroupeId(groupeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<NageurDTO> getNageursByClub(String club) {
        return nageurRepository.findByClub(club)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private NageurDTO convertToDTO(Nageur nageur) {
        NageurDTO dto = new NageurDTO();
        dto.setId(nageur.getId());
        dto.setNom(nageur.getNom());
        dto.setPrenom(nageur.getPrenom());
        dto.setEmail(nageur.getEmail());
        dto.setNiveau(nageur.getNiveau());
        dto.setDateNaissance(nageur.getDateNaissance());
        dto.setClub(nageur.getClub());
        dto.setSexe(nageur.getSexe());
        dto.setLicence(nageur.getLicence());
        dto.setTelephone(nageur.getTelephone());

        if (nageur.getGroupe() != null) {
            dto.setGroupeId(nageur.getGroupe().getId());
            dto.setGroupeNom(nageur.getGroupe().getNom());
        }

        return dto;
    }

    private Nageur convertToEntity(NageurRequest request) {
        Nageur nageur = new Nageur();
        nageur.setNom(request.getNom());
        nageur.setPrenom(request.getPrenom());
        nageur.setEmail(request.getEmail());
        nageur.setMotDePasse(request.getMotDePasse());
        nageur.setNiveau(request.getNiveau());
        nageur.setDateNaissance((Date) request.getDateNaissance());
        nageur.setClub(request.getClub());
        nageur.setSexe(request.getSexe());
        nageur.setLicence(request.getLicence());
        return nageur;
    }

    @Override
    public long countSwimmers() {
        return nageurRepository.count();
    }

    @Override
    public List<NageurDTO> getNageursByNiveau(String niveau) {
        List<Nageur> nageurs = nageurRepository.findByNiveau(Niveau.valueOf(niveau));
        return nageurs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
