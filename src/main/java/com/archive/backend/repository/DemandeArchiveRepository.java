package com.archive.backend.repository;

import com.archive.backend.model.DemandeArchive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

public interface DemandeArchiveRepository extends JpaRepository<DemandeArchive, Long> {

    @Modifying
    @Transactional
    void deleteByArchiveId(Long archiveId);

    // ✅ anti-doublon
    boolean existsByArchiveIdAndDemandeurIdAndStatut(Long archiveId, Long demandeurId, String statut);

    // ✅ pagination + tri (admin/agent)
    Page<DemandeArchive> findAllByOrderByDateDemandeDesc(Pageable pageable);

    // ✅ pagination + tri (employe: ses demandes)
    Page<DemandeArchive> findByDemandeur_EmailIgnoreCaseOrderByDateDemandeDesc(String email, Pageable pageable);

    // ✅ dashboard / stats (optionnel)
    long countByStatut(String statut);
    long countByDemandeurIdAndStatut(Long demandeurId, String statut);
}