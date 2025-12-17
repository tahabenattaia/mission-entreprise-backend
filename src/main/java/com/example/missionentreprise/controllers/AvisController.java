package com.example.missionentreprise.controllers;

import com.example.missionentreprise.dtos.AvisDto;
import com.example.missionentreprise.entities.Avis;
import com.example.missionentreprise.entities.StatutAvis;
import com.example.missionentreprise.Services.AvisService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/avis")
@CrossOrigin(origins = "http://localhost:4200")
public class AvisController {

    @Autowired
    private AvisService avisService;

    /**
     * Créer un nouvel avis (depuis la landing page)
     */
    @PostMapping
    public ResponseEntity<?> creerAvis(@Valid @RequestBody AvisDto avisDto, HttpServletRequest request) {
        try {
            String ipAddress = getClientIpAddress(request);
            String userAgent = request.getHeader("User-Agent");

            Avis nouvelAvis = avisService.creerAvis(avisDto, ipAddress, userAgent);
            AvisDto responseDto = avisService.convertToDto(nouvelAvis);

            return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Erreur lors de la création de l'avis");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer tous les avis avec pagination
     */
    @GetMapping
    public ResponseEntity<Page<AvisDto>> getTousLesAvis(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateCreation") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Page<Avis> avisPage = avisService.getTousLesAvis(page, size, sortBy, sortDir);
        Page<AvisDto> avisDtoPage = avisPage.map(avisService::convertToDto);

        return ResponseEntity.ok(avisDtoPage);
    }

    /**
     * Récupérer tous les avis sans pagination (pour l'admin)
     */
    @GetMapping("/all")
    public ResponseEntity<List<AvisDto>> getTousLesAvisSansPagination() {
        List<Avis> avis = avisService.getTousLesAvis();
        List<AvisDto> avisDto = avisService.convertToDtoList(avis);
        return ResponseEntity.ok(avisDto);
    }

    /**
     * Récupérer les avis par statut
     */
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<AvisDto>> getAvisParStatut(@PathVariable StatutAvis statut) {
        List<Avis> avis = avisService.getAvisParStatut(statut);
        List<AvisDto> avisDto = avisService.convertToDtoList(avis);
        return ResponseEntity.ok(avisDto);
    }

    /**
     * Récupérer les avis par statut avec pagination
     */
    @GetMapping("/statut/{statut}/page")
    public ResponseEntity<Page<AvisDto>> getAvisParStatutAvecPagination(
            @PathVariable StatutAvis statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Avis> avisPage = avisService.getAvisParStatut(statut, page, size);
        Page<AvisDto> avisDtoPage = avisPage.map(avisService::convertToDto);

        return ResponseEntity.ok(avisDtoPage);
    }

    /**
     * Rechercher dans les avis
     */
    @GetMapping("/recherche")
    public ResponseEntity<Page<AvisDto>> rechercherAvis(
            @RequestParam String terme,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) StatutAvis statut) {

        Page<Avis> avisPage;
        if (statut != null) {
            avisPage = avisService.rechercherAvisParStatut(terme, statut, page, size);
        } else {
            avisPage = avisService.rechercherAvis(terme, page, size);
        }

        Page<AvisDto> avisDtoPage = avisPage.map(avisService::convertToDto);
        return ResponseEntity.ok(avisDtoPage);
    }

    /**
     * Récupérer un avis par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<AvisDto> getAvisById(@PathVariable Long id) {
        Optional<Avis> avis = avisService.getAvisById(id);
        if (avis.isPresent()) {
            AvisDto avisDto = avisService.convertToDto(avis.get());
            return ResponseEntity.ok(avisDto);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Marquer un avis comme lu
     */
    @PutMapping("/{id}/marquer-lu")
    public ResponseEntity<AvisDto> marquerCommeLu(@PathVariable Long id) {
        try {
            Avis avis = avisService.marquerCommeLu(id);
            AvisDto avisDto = avisService.convertToDto(avis);
            return ResponseEntity.ok(avisDto);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Archiver un avis
     */
    @PutMapping("/{id}/archiver")
    public ResponseEntity<AvisDto> archiverAvis(@PathVariable Long id) {
        try {
            Avis avis = avisService.archiverAvis(id);
            AvisDto avisDto = avisService.convertToDto(avis);
            return ResponseEntity.ok(avisDto);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Supprimer un avis
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> supprimerAvis(@PathVariable Long id) {
        try {
            avisService.supprimerAvis(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Avis supprimé avec succès");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.notFound().header(error.get("message")).build();
        }
    }

    /**
     * Obtenir les statistiques des avis
     */
    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> getStatistiques() {
        Map<String, Object> stats = avisService.getStatistiques();
        return ResponseEntity.ok(stats);
    }

    /**
     * Obtenir les avis récents
     */
    @GetMapping("/recents")
    public ResponseEntity<List<AvisDto>> getAvisRecents(@RequestParam(defaultValue = "5") int limite) {
        List<Avis> avis = avisService.getAvisRecents(limite);
        List<AvisDto> avisDto = avisService.convertToDtoList(avis);
        return ResponseEntity.ok(avisDto);
    }

    /**
     * Obtenir le nombre d'avis non lus
     */
    @GetMapping("/non-lus/count")
    public ResponseEntity<Map<String, Long>> getNombreAvisNonLus() {
        long count = avisService.getNombreAvisNonLus();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

    /**
     * Actions en lot
     */

    /**
     * Marquer tous les avis comme lus
     */
    @PutMapping("/marquer-tous-lus")
    public ResponseEntity<Map<String, String>> marquerTousCommeLus() {
        avisService.marquerTousCommeLus();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Tous les avis ont été marqués comme lus");
        return ResponseEntity.ok(response);
    }

    /**
     * Archiver tous les avis lus
     */
    @PutMapping("/archiver-tous-lus")
    public ResponseEntity<Map<String, String>> archiverTousLesAvisLus() {
        avisService.archiverTousLesAvisLus();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Tous les avis lus ont été archivés");
        return ResponseEntity.ok(response);
    }

    /**
     * Nettoyer les anciennes archives
     */
    @DeleteMapping("/nettoyer-archives")
    public ResponseEntity<Map<String, Object>> nettoyerAnciennesArchives() {
        int nombreSupprimes = avisService.nettoyerAnciennesArchives();
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Nettoyage terminé");
        response.put("nombreSupprimes", nombreSupprimes);
        return ResponseEntity.ok(response);
    }

    /**
     * Utilitaire pour obtenir l'adresse IP du client
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedForHeader = request.getHeader("X-Forwarded-For");
        if (xForwardedForHeader == null) {
            return request.getRemoteAddr();
        } else {
            // X-Forwarded-For peut contenir plusieurs IPs, prendre la première
            return xForwardedForHeader.split(",")[0].trim();
        }
    }
}
