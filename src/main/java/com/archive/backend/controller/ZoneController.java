package com.archive.backend.controller;

import com.archive.backend.model.Zone;
import com.archive.backend.service.ZoneService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/zones")
public class ZoneController {

    private final ZoneService service;

    public ZoneController(ZoneService service) {
        this.service = service;
    }

    @GetMapping
    public List<Zone> getAll() {
        return service.findAll();
    }

    @PostMapping
    public Zone create(@RequestBody Zone z) {
        return service.save(z);
    }

    /**
     * ✏️ Modifier une zone existante
     */
    @PutMapping("/{id}")
    public ResponseEntity<Zone> update(@PathVariable Long id, @RequestBody Zone zone) {
        Zone updated = service.update(id, zone);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}