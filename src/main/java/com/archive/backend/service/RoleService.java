package com.archive.backend.service;

import com.archive.backend.model.Role;
import com.archive.backend.repository.RoleRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RoleService {

    private final RoleRepository repository;

    public RoleService(RoleRepository repository) {
        this.repository = repository;
    }

    public List<Role> findAll() {
        return repository.findAll();
    }

    public Role save(Role r) {
        return repository.save(r);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}