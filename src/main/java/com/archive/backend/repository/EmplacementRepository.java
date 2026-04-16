package com.archive.backend.repository;

import com.archive.backend.model.Emplacement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmplacementRepository
        extends JpaRepository<Emplacement, Long> {
}