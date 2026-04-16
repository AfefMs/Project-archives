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

    public void delete(Long id) {
        repository.deleteById(id);
    }
}