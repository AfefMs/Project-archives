package com.archive.backend.controller;

import com.archive.backend.dto.MouvementArchiveDto;
import com.archive.backend.model.MouvementArchive;
import com.archive.backend.service.MouvementArchiveService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mouvements")
public class MouvementArchiveController {

    private final MouvementArchiveService service;

    public MouvementArchiveController(MouvementArchiveService service) {
        this.service = service;
    }

    @GetMapping
    public Page<MouvementArchiveDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return service.findAll(page, size);
    }

    @PostMapping
    public MouvementArchiveDto create(@RequestBody MouvementArchive m) {
        return service.save(m);
    }
}