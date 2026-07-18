package com.archive.backend.controller;

import com.archive.backend.dto.ClassificationResultDto;
import com.archive.backend.service.ClassificationIAService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 🤖 CONTRÔLEUR IA
 * Expose les fonctionnalités d'intelligence artificielle du système
 */
@RestController
@RequestMapping("/api/ai")
public class IAController {

    private final ClassificationIAService classificationService;

    public IAController(ClassificationIAService classificationService) {
        this.classificationService = classificationService;
    }

    /**
     * 🎯 Classifie automatiquement une archive en fonction de son titre et description
     *
     * Requête POST : /api/ai/classify
     * Body JSON : { "titre": "...", "description": "..." }
     */
    @PostMapping("/classify")
    public ClassificationResultDto classifier(@RequestBody Map<String, String> body) {
        String titre = body.get("titre");
        String description = body.get("description");
        return classificationService.classifier(titre, description);
    }
}