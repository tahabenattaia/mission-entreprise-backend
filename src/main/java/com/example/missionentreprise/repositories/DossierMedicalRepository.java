package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.DossierMedical;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DossierMedicalRepository extends JpaRepository<DossierMedical, Long> {

    Optional<DossierMedical> findByNageurId(Long nageurId);

    @Query("SELECT dm FROM DossierMedical dm WHERE dm.nageur.id = :nageurId")
    Optional<DossierMedical> findByNageur(@Param("nageurId") Long nageurId);

    boolean existsByNageurId(Long nageurId);


    @Modifying
    @Transactional
    @Query("DELETE FROM DossierMedical d WHERE d.nageur.id = :nageurId")
    void deleteByNageurId(@Param("nageurId") Long nageurId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM dossier_medical WHERE nageur_id = :nageurId", nativeQuery = true)
    void deleteByNageurIdNative(@Param("nageurId") Long nageurId);

}
