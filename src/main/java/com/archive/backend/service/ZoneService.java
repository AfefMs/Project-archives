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

    public Zone save(Zone z) {
        return repository.save(z);
    }

    /**
     * ✏️ Modifier une zone existante
     */
    public Zone update(Long id, Zone zoneModifiee) {
        Zone zone = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zone introuvable avec ID: " + id));
        zone.setNom(zoneModifiee.getNom());
        return repository.save(zone);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}