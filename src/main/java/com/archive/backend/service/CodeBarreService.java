package com.archive.backend.service;

import com.archive.backend.model.CodeBarre;
import com.archive.backend.repository.CodeBarreRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CodeBarreService {

    private final CodeBarreRepository repository;

    public CodeBarreService(CodeBarreRepository repository) {
        this.repository = repository;
    }

    public List<CodeBarre> findAll() {
        return repository.findAll();
    }

    public Optional<CodeBarre> findByValeur(String valeur) {
        return repository.findByValeur(valeur);
    }

    public CodeBarre save(CodeBarre code) {
        return repository.save(code);
    }
}