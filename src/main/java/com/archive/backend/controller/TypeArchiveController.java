package com.archive.backend.controller;

import com.archive.backend.model.TypeArchive;
import com.archive.backend.service.TypeArchiveService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/types")
public class TypeArchiveController {

    private final TypeArchiveService service;

    public TypeArchiveController(TypeArchiveService service) {
        this.service = service;
    }

    @GetMapping
    public List<TypeArchive> getAll() {
        return service.findAll();
    }

    @PostMapping
    public TypeArchive create(@RequestBody TypeArchive t) {
        return service.save(t);
    }

    @PutMapping("/{id}")
    public TypeArchive update(@PathVariable Long id, @RequestBody TypeArchive t) {
        return service.update(id, t);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}