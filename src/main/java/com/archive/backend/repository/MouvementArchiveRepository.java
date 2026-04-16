package com.archive.backend.repository;

import com.archive.backend.model.MouvementArchive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

public interface MouvementArchiveRepository extends JpaRepository<MouvementArchive, Long> {

    @Modifying
    @Transactional
    void deleteByArchiveId(Long archiveId);
}