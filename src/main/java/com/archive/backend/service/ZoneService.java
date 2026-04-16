package com.archive.backend.service;

import com.archive.backend.model.Zone;
import com.archive.backend.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ZoneService {

    private final ZoneRepository repository;

    public ZoneService(ZoneRepository repository) {
        this.repository = repository;
    }

    public List<Zone> findAll() {
        return repository.findAll();
    }

    public Zone save(Zone zone) {
        return repository.save(zone);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}