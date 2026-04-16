package com.archive.backend.repository;

import com.archive.backend.model.Zone;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ZoneRepository
        extends JpaRepository<Zone, Long> {
}