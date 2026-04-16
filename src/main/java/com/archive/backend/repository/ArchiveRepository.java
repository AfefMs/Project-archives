package com.archive.backend.repository;

import com.archive.backend.model.Archive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Date;

public interface ArchiveRepository extends JpaRepository<Archive, Long>, JpaSpecificationExecutor<Archive> {

    long countByDateCreationBetween(Date startDate, Date endDate);

    // ✅ Ajout pour Dashboard /stats
    long countByDisponible(Boolean disponible);
}