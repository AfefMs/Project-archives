package com.archive.backend.service;

import com.archive.backend.model.TypeArchive;
import com.archive.backend.repository.TypeArchiveRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TypeArchiveService {

    private final TypeArchiveRepository repository;

    public TypeArchiveService(TypeArchiveRepository repository) {
        this.repository = repository;
    }

    public List<TypeArchive> findAll() {
        return repository.findAll();
    }

    public TypeArchive save(TypeArchive t) {
        return repository.save(t);
    }

    public TypeArchive update(Long id, TypeArchive t) {
        TypeArchive existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type d'archive introuvable"));

        existing.setLibelle(t.getLibelle());
        existing.setDescription(t.getDescription());

        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}