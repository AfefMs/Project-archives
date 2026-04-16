package com.archive.backend.repository;

import com.archive.backend.model.CodeBarre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface CodeBarreRepository extends JpaRepository<CodeBarre, Long> {

    Optional<CodeBarre> findByValeur(String valeur);

    @Modifying
    @Transactional
    void deleteByArchiveId(Long archiveId);
}