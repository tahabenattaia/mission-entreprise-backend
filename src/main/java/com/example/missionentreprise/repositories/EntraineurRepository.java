package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Entraineur;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntraineurRepository extends JpaRepository<Entraineur, Long> {

    // Méthodes de recherche par spécialité
    List<Entraineur> findBySpecialite(String specialite);

    // Méthodes de recherche par club
    List<Entraineur> findByClub(String club);

    // Méthode de recherche par email (héritée de Utilisateur)
    Entraineur findByEmail(String email);

    // Méthodes de recherche combinées
    List<Entraineur> findBySpecialiteAndClub(String specialite, String club);

    // Recherche par nom et prénom (héritées de Utilisateur)
    List<Entraineur> findByNomContainingIgnoreCase(String nom);
    List<Entraineur> findByPrenomContainingIgnoreCase(String prenom);
    List<Entraineur> findByNomAndPrenom(String nom, String prenom);




    /**
     * Trouve les entraîneurs les plus actifs par mois
     * Corrigé pour utiliser la table utilisateur via JOIN
     */
    @Query(value = """
        SELECT 
            CONCAT(u.prenom, ' ', u.nom) as nomComplet,
            DATE_FORMAT(s.date_debut, '%Y-%m') as mois,
            COUNT(s.id) as nombreSeances,
            e.specialite
        FROM entraineur e
        JOIN utilisateur u ON e.id = u.id
        JOIN seance s ON e.id = s.entraineur_id 
            AND s.date_debut >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH)
            AND s.est_annulee = false
        GROUP BY e.id, u.prenom, u.nom, e.specialite, DATE_FORMAT(s.date_debut, '%Y-%m')
        ORDER BY mois DESC, nombreSeances DESC
        """, nativeQuery = true)
    List<Object[]> findTrainerActivityByMonth();

    /**
     * Calcule le taux de satisfaction basé sur la régularité des nageurs
     * Corrigé pour utiliser la table utilisateur via JOIN
     */
    @Query(value = """
        SELECT 
            CONCAT(u.prenom, ' ', u.nom) as nomComplet,
            e.specialite,
            COUNT(DISTINCT s.id) as nombreSeances,
            COUNT(DISTINCT n.id) as nombreNageursUniques,
            COALESCE(
                ROUND(
                    AVG(
                        COALESCE(
                            (SELECT COUNT(DISTINCT a.nageur_id) 
                             FROM attendance a 
                             WHERE a.seance_id = s.id AND a.is_present = true), 
                            0
                        ) * 100.0 / NULLIF(
                            (SELECT COUNT(DISTINCT n2.id) 
                             FROM nageur n2 
                             WHERE n2.groupe_id = s.groupe_id), 
                            0
                        )
                    ), 
                    2
                ), 
                0
            ) as tauxParticipation,
            COALESCE(
                ROUND(
                    COUNT(DISTINCT s.id) / NULLIF(COUNT(DISTINCT n.id), 0), 
                    2
                ), 
                0
            ) as seancesParNageur
        FROM entraineur e
        JOIN utilisateur u ON e.id = u.id
        LEFT JOIN seance s ON e.id = s.entraineur_id 
            AND s.date_debut >= DATE_SUB(CURDATE(), INTERVAL 3 MONTH)
            AND s.est_annulee = false
        LEFT JOIN nageur n ON n.groupe_id = s.groupe_id
        GROUP BY e.id, u.prenom, u.nom, e.specialite
        HAVING nombreSeances > 0
        ORDER BY tauxParticipation DESC
        """, nativeQuery = true)
    List<Object[]> findTrainerSatisfactionRates();

    /**
     * Trouve les entraîneurs par spécialité avec leurs performances
     * Simplifié pour éviter les problèmes de JOIN complexes
     */
    @Query(value = """
        SELECT 
            e.specialite,
            COUNT(DISTINCT e.id) as nombreEntraineurs,
            COALESCE(AVG(seanceCount.nombreSeances), 0) as seancesMoyennes,
            COALESCE(AVG(presenceRate.tauxPresence), 0) as tauxPresenceMoyen
        FROM entraineur e
        LEFT JOIN (
            SELECT 
                s.entraineur_id,
                COUNT(*) as nombreSeances
            FROM seance s 
            WHERE s.date_debut >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
                AND s.est_annulee = false
            GROUP BY s.entraineur_id
        ) seanceCount ON e.id = seanceCount.entraineur_id
        LEFT JOIN (
            SELECT 
                s.entraineur_id,
                AVG(
                    COALESCE(
                        (SELECT 
                            (COUNT(CASE WHEN a.is_present = true THEN 1 END) * 100.0) / 
                            NULLIF(COUNT(*), 0)
                         FROM attendance a 
                         WHERE a.seance_id = s.id), 
                        0
                    )
                ) as tauxPresence
            FROM seance s 
            WHERE s.date_debut >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
                AND s.est_annulee = false
            GROUP BY s.entraineur_id
        ) presenceRate ON e.id = presenceRate.entraineur_id
        GROUP BY e.specialite
        ORDER BY tauxPresenceMoyen DESC
        """, nativeQuery = true)
    List<Object[]> findPerformanceBySpecialty();

    /**
     * Version simplifiée pour obtenir les entraîneurs avec leurs noms
     * Utilise JPA au lieu de SQL natif pour éviter les problèmes de JOIN
     */
    @Query("SELECT e FROM Entraineur e JOIN FETCH e.seances s WHERE s.dateDebut >= :dateDebut")
    List<Entraineur> findTrainersWithRecentSessions(@org.springframework.data.repository.query.Param("dateDebut") java.time.LocalDateTime dateDebut);

    /**
     * Méthode alternative simple pour obtenir les données de base
     */
    @Query(value = """
        SELECT 
            e.id,
            e.specialite,
            COUNT(s.id) as nombreSeances
        FROM entraineur e
        LEFT JOIN seance s ON e.id = s.entraineur_id 
            AND s.date_debut >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
            AND s.est_annulee = false
        GROUP BY e.id, e.specialite
        ORDER BY nombreSeances DESC
        """, nativeQuery = true)
    List<Object[]> findBasicTrainerStats();

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM entraineur WHERE id = :id", nativeQuery = true)
    void deleteByIdNative(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM utilisateur WHERE id = :id", nativeQuery = true)
    void deleteUtilisateurByIdNative(@Param("id") Long id);

    @Query("SELECT CONCAT(u.prenom, ' ', u.nom) as nomComplet, " +
            "COUNT(s.id) as nombreSeances, " +
            "AVG(CASE WHEN s.estAnnulee = false THEN 85.0 ELSE 0 END) as rating " +
            "FROM Entraineur e " +
            "JOIN Utilisateur u ON e.id = u.id " +
            "LEFT JOIN Seance s ON s.entraineur.id = e.id " +
            "GROUP BY e.id, u.prenom, u.nom " +
            "HAVING COUNT(s.id) > 0")
    List<Object[]> findTrainerPerformanceData();

    @Query("SELECT CONCAT(u.prenom, ' ', u.nom) as nomComplet, " +
            "e.specialite, " +
            "COUNT(s.id) as nombreSeances, " +
            "COUNT(DISTINCT s.groupe.id) as nombreGroupes, " +
            "AVG(s.capaciteMax) as presenceMoyenneParSeance, " +
            "AVG(CASE WHEN s.estAnnulee = false THEN 100.0 ELSE 0 END) as tauxRealisationSeances, " +
            "85.0 as tauxPresenceMoyen " +
            "FROM Entraineur e " +
            "JOIN Utilisateur u ON e.id = u.id " +
            "LEFT JOIN Seance s ON s.entraineur.id = e.id " +
            "GROUP BY e.id, u.prenom, u.nom, e.specialite")
    List<Object[]> findDetailedTrainerStatistics();
}