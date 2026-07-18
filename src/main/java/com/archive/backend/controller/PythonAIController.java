package com.archive.backend.controller;

import com.archive.backend.service.PythonAIService;
import com.archive.backend.service.SuggestionStockageService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 🐍 CONTRÔLEUR IA (Python + Java hybride)
 *
 * - Python : OCR + Classification
 * - Java : Suggestion de stockage basée sur la BDD réelle
 */
@RestController
@RequestMapping("/api/ai-python")
public class PythonAIController {

    private final PythonAIService pythonAIService;
    private final SuggestionStockageService suggestionStockageService;

    public PythonAIController(
            PythonAIService pythonAIService,
            SuggestionStockageService suggestionStockageService
    ) {
        this.pythonAIService = pythonAIService;
        this.suggestionStockageService = suggestionStockageService;
    }

    /**
     * 🧠 Classification texte (via Python)
     */
    @PostMapping("/classify")
    public Map<String, Object> classifier(@RequestBody Map<String, String> body) {
        String titre = body.get("titre");
        String description = body.get("description");
        return pythonAIService.classifierAvecPython(titre, description);
    }

    /**
     * 📸 OCR (via Python)
     */
    @PostMapping("/ocr")
    public Map<String, Object> ocr(@RequestParam("fichier") MultipartFile fichier) {
        return pythonAIService.ocrAvecPython(fichier);
    }

    /**
     * 🚀 Analyse complète OCR + Classification (via Python)
     */
    @PostMapping("/analyze")
    public Map<String, Object> analyser(@RequestParam("fichier") MultipartFile fichier) {
        return pythonAIService.analyserComplet(fichier);
    }

    /**
     * 🎯 ANALYSE + SUGGESTION STOCKAGE (Python + Java)
     *
     * 1. Python : OCR + Classification
     * 2. Java : Suggestion stockage basée sur la BDD réelle
     */
    @PostMapping("/analyze-with-storage")
    @SuppressWarnings("unchecked")
    public Map<String, Object> analyserAvecStockage(@RequestParam("fichier") MultipartFile fichier) {
        // 1. Appeler Python pour OCR + Classification
        Map<String, Object> resultatPython = pythonAIService.analyserComplet(fichier);

        // Vérifier le succès
        Object succes = resultatPython.get("succes");
        if (succes == null || !((Boolean) succes)) {
            return resultatPython;
        }

        // 2. Extraire le type détecté par l'IA Python
        Map<String, Object> classification = (Map<String, Object>) resultatPython.get("classification");
        String typeDetecte = null;

        if (classification != null) {
            typeDetecte = (String) classification.get("libelle_lisible");
            if (typeDetecte == null) {
                typeDetecte = (String) classification.get("type_suggere");
            }
        }

        System.out.println("🎯 Type détecté par IA : " + typeDetecte);

        // 3. Si type détecté, chercher la suggestion en BDD (Java)
        Map<String, Object> suggestion;
        if (typeDetecte != null && !typeDetecte.equalsIgnoreCase("Autre")) {
            suggestion = suggestionStockageService.suggererStockage(typeDetecte);
        } else {
            suggestion = new HashMap<>();
            suggestion.put("succes", false);
            suggestion.put("message", "⚠️ Type non détecté, impossible de suggérer un stockage");
        }

        // 4. Combiner tout dans la réponse
        resultatPython.put("suggestion_stockage", suggestion);
        resultatPython.put("message", "🎯 Analyse complète + suggestion (BDD)");

        return resultatPython;
    }

    /**
     * 🗺️ Suggestion stockage simple (par type)
     */
    @GetMapping("/suggestion/stockage/{typeArchive}")
    public Map<String, Object> suggererStockage(@PathVariable String typeArchive) {
        return suggestionStockageService.suggererStockage(typeArchive);
    }

    /**
     * 📊 Top archives populaires
     */
    @GetMapping("/prediction/top-archives")
    public Map<String, Object> topArchives() {
        return pythonAIService.topArchivesPopulaires();
    }

    /**
     * 📊 Stats par type
     */
    @GetMapping("/prediction/stats-types")
    public Map<String, Object> statsTypes() {
        return pythonAIService.statsParType();
    }
}