package com.archive.backend.controller;

import com.archive.backend.model.Emplacement;
import com.archive.backend.service.EmplacementService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/emplacements")
public class EmplacementController {

    private final EmplacementService service;

    public EmplacementController(EmplacementService service) {
        this.service = service;
    }

    @GetMapping
    public List<Emplacement> getAll() {
        return service.findAll();
    }

    @PostMapping
    public Emplacement create(@RequestBody Emplacement e) {
        return service.save(e);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}