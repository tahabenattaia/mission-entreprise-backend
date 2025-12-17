package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.AttendanceService;
import com.example.missionentreprise.Services.NageurServiceImpl;
import com.example.missionentreprise.Services.PdfGeneratorService;
import com.example.missionentreprise.dtos.*;
import com.example.missionentreprise.Services.NageurService;
import com.example.missionentreprise.entities.Nageur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/nageurs")
public class NageurController {

    private final NageurService nageurService;

    @Autowired
    private NageurServiceImpl nageurServiceImpl;

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    public NageurController(NageurService nageurService) {
        this.nageurService = nageurService;
    }

    @GetMapping
    public ResponseEntity<List<NageurDTO>> getAllNageurs() {
        List<NageurDTO> nageurs = nageurService.getAllNageurs();
        return ResponseEntity.ok(nageurs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NageurDTO> getNageurById(@PathVariable Long id) {
        NageurDTO nageur = nageurService.getNageurById(id);
        return ResponseEntity.ok(nageur);
    }

    @PostMapping()
    public ResponseEntity<NageurDTO> createNageur(@RequestBody NageurRequest nageurRequest) {
        NageurDTO createdNageur = nageurService.createNageur(nageurRequest);
        return new ResponseEntity<>(createdNageur, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NageurDTO> updateNageur(@PathVariable Long id, @RequestBody NageurRequest nageurRequest) {
        NageurDTO updatedNageur = nageurService.updateNageur(id, nageurRequest);
        return ResponseEntity.ok(updatedNageur);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNageur(@PathVariable Long id) {
        nageurService.deleteNageur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/groupe/{groupeId}")
    public ResponseEntity<List<NageurDTO>> getNageursByGroupeId(@PathVariable Long groupeId) {
        List<NageurDTO> nageurs = nageurService.getNageursByGroupeId(groupeId);
        return ResponseEntity.ok(nageurs);
    }

    @GetMapping("/club/{club}")
    public ResponseEntity<List<NageurDTO>> getNageursByClub(@PathVariable String club) {
        List<NageurDTO> nageurs = nageurService.getNageursByClub(club);
        return ResponseEntity.ok(nageurs);
    }
    @GetMapping("/count")
    public long getNageurCount() {
        return nageurService.countSwimmers();

    }
    @GetMapping("/niveau/{niveau}")
    public List<NageurDTO> getNageursByNiveau(@PathVariable String niveau) {
        return nageurService.getNageursByNiveau(niveau);
    }

    @GetMapping("/{id}/with-medical-record")
    public ResponseEntity<NageurDetailsDTO> getNageurWithMedicalRecord(@PathVariable Long id) {
        try {
            NageurDetailsDTO nageurDetails = nageurService.getNageurWithMedicalRecord(id);
            if (nageurDetails != null) {
                return ResponseEntity.ok(nageurDetails);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des détails du nageur: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}/medical-record/download")
    public ResponseEntity<Resource> downloadMedicalRecord(@PathVariable Long id) {
        try {
            // Récupérer le nageur avec son dossier médical
            NageurDetailsDTO nageurDetails = nageurService.getNageurWithMedicalRecord(id);
            if (nageurDetails == null) {
                return ResponseEntity.notFound().build();
            }

            // Générer le PDF
            byte[] pdfBytes = pdfGeneratorService.generateMedicalRecordPdf(nageurDetails);

            if (pdfBytes != null && pdfBytes.length > 0) {
                String fileName = "dossier_medical_" + nageurDetails.getNom() + "_" + nageurDetails.getPrenom() + ".pdf";

                ByteArrayResource resource = new ByteArrayResource(pdfBytes);

                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .contentLength(pdfBytes.length)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.internalServerError().build();
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la génération du PDF: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // 🆕 Nouveau endpoint pour récupérer les présences d'un nageur
    @GetMapping("/{nageurId}/attendances")
    public ResponseEntity<List<AttendanceResDTO>> getNageurAttendances(@PathVariable Long nageurId) {
        List<AttendanceResDTO> attendances = attendanceService.getAttendancesByNageurId(nageurId);
        return ResponseEntity.ok(attendances);
    }

    // 🆕 Nouveau endpoint pour les statistiques de présence d'un nageur
    @GetMapping("/{nageurId}/attendance-stats")
    public ResponseEntity<AttendanceStatisticsDTO> getNageurAttendanceStats(@PathVariable Long nageurId) {
        AttendanceStatisticsDTO stats = attendanceService.getAttendanceStatsByNageurId(nageurId);
        return ResponseEntity.ok(stats);
    }

}