package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Nageur;
import com.example.missionentreprise.entities.Niveau;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NageurRepository extends JpaRepository<Nageur, Long> {
    // Find nageurs by groupe id
    List<Nageur> findByGroupeId(Long groupeId);

    // Find nageurs by club
    List<Nageur> findByClub(String club);

    // Find nageurs by niveau
    List<Nageur> findByNiveau(Niveau niveau);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM nageur WHERE id = :id", nativeQuery = true)
    void deleteByIdNative(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM utilisateur WHERE id = :id", nativeQuery = true)
    void deleteUtilisateurByIdNative(@Param("id") Long id);

}