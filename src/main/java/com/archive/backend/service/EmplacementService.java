package com.archive.backend.service;

import com.archive.backend.model.Emplacement;
import com.archive.backend.repository.EmplacementRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmplacementService {

    private final EmplacementRepository repository;

    public EmplacementService(EmplacementRepository repository) {
        this.repository = repository;
    }

    public List<Emplacement> findAll() {
        return repository.findAll();
    }

    public Emplacement save(Emplacement e) {
        return repository.save(e);
    }

    /**
     * ✏️ Modifier un emplacement existant
     */
    public Emplacement update(Long id, Emplacement emplacementModifie) {
        Emplacement emplacement = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emplacement introuvable avec ID: " + id));
        emplacement.setCode(emplacementModifie.getCode());
        emplacement.setZone(emplacementModifie.getZone());
        return repository.save(emplacement);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}