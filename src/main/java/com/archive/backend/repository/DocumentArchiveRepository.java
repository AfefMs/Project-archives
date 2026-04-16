package com.archive.backend.repository;

import com.archive.backend.model.DocumentArchive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface DocumentArchiveRepository extends JpaRepository<DocumentArchive, Long> {
    List<DocumentArchive> findByArchiveId(Long archiveId);

    @Modifying
    @Transactional
    void deleteByArchiveId(Long archiveId);
}