package com.archive.backend.repository;

import com.archive.backend.model.TypeArchive;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TypeArchiveRepository
        extends JpaRepository<TypeArchive, Long> {
}