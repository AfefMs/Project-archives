package com.archive.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 🐍 SERVICE JAVA QUI COMMUNIQUE AVEC LE MICROSERVICE PYTHON
 *
 * Envoie les requêtes vers l'API IA Python (port 5001)
 *
 * Modules disponibles :
 * - 🧠 Classification
 * - 📸 OCR
 * - 🚀 Analyse complète (OCR + Classification)
 * - 🎯 Analyse + Suggestion de stockage
 * - 📊 Prédictions
 * - 🗺️ Suggestions de stockage
 */
@Service
public class PythonAIService {

    // 🌐 URL du microservice Python
    @Value("${python.ai.service.url:http://localhost:5001}")
    private String pythonServiceUrl;

    private final RestTemplate restTemplate;

    public PythonAIService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * 🧠 CLASSIFICATION : Envoie titre + description au Python
     */
    public Map<String, Object> classifierAvecPython(String titre, String description) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = new HashMap<>();
            body.put("titre", titre != null ? titre : "");
            body.put("description", description != null ? description : "");

            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

            Map<String, Object> response = restTemplate.postForObject(
                    pythonServiceUrl + "/classify",
                    request,
                    Map.class
            );

            return response;

        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("succes", false);
            erreur.put("erreur", "Impossible de contacter le service IA Python");
            erreur.put("message", e.getMessage());
            return erreur;
        }
    }

    /**
     * 📸 OCR : Envoie une image au Python pour extraction de texte
     */
    public Map<String, Object> ocrAvecPython(MultipartFile fichier) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            ByteArrayResource fileResource = new ByteArrayResource(fichier.getBytes()) {
                @Override
                public String getFilename() {
                    return fichier.getOriginalFilename();
                }
            };

            body.add("fichier", fileResource);

            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

            Map<String, Object> response = restTemplate.postForObject(
                    pythonServiceUrl + "/ocr/extract",
                    request,
                    Map.class
            );

            return response;

        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("succes", false);
            erreur.put("erreur", "Erreur OCR : " + e.getMessage());
            return erreur;
        }
    }

    /**
     * 🚀 ANALYSE COMPLÈTE : OCR + Classification en 1 appel
     */
    public Map<String, Object> analyserComplet(MultipartFile fichier) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            ByteArrayResource fileResource = new ByteArrayResource(fichier.getBytes()) {
                @Override
                public String getFilename() {
                    return fichier.getOriginalFilename();
                }
            };

            body.add("fichier", fileResource);

            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

            Map<String, Object> response = restTemplate.postForObject(
                    pythonServiceUrl + "/analyze",
                    request,
                    Map.class
            );

            return response;

        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("succes", false);
            erreur.put("erreur", "Erreur analyse : " + e.getMessage());
            return erreur;
        }
    }

    /**
     * 🎯 ANALYSE COMPLÈTE + SUGGESTION DE STOCKAGE ⭐ NOUVEAU !
     *
     * En 1 seul appel :
     * 1. OCR : Extrait le texte
     * 2. Classification : Identifie le type d'archive
     * 3. Suggestion stockage : Recommande zone + emplacement
     */
    public Map<String, Object> analyserAvecStockage(MultipartFile fichier) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            ByteArrayResource fileResource = new ByteArrayResource(fichier.getBytes()) {
                @Override
                public String getFilename() {
                    return fichier.getOriginalFilename();
                }
            };

            body.add("fichier", fileResource);

            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

            Map<String, Object> response = restTemplate.postForObject(
                    pythonServiceUrl + "/analyze-with-storage",
                    request,
                    Map.class
            );

            return response;

        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("succes", false);
            erreur.put("erreur", "Erreur analyse+stockage : " + e.getMessage());
            return erreur;
        }
    }

    /**
     * 🗺️ SUGGESTION DE STOCKAGE : Basé sur le type d'archive ⭐ NOUVEAU !
     */
    public Map<String, Object> suggererStockage(String typeArchive) {
        try {
            String url = pythonServiceUrl + "/suggestion/stockage/" + typeArchive;

            Map<String, Object> response = restTemplate.getForObject(
                    url,
                    Map.class
            );

            return response;

        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("succes", false);
            erreur.put("erreur", "Erreur suggestion stockage : " + e.getMessage());
            return erreur;
        }
    }

    /**
     * 📋 TOUS LES MAPPINGS Type → Zone ⭐ NOUVEAU !
     */
    public Map<String, Object> tousLesMappings() {
        try {
            Map<String, Object> response = restTemplate.getForObject(
                    pythonServiceUrl + "/suggestion/tous-mappings",
                    Map.class
            );

            return response;

        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("succes", false);
            erreur.put("erreur", e.getMessage());
            return erreur;
        }
    }

    /**
     * 📊 PRÉDICTION : Top archives populaires
     */
    public Map<String, Object> topArchivesPopulaires() {
        try {
            Map<String, Object> response = restTemplate.getForObject(
                    pythonServiceUrl + "/prediction/top-archives",
                    Map.class
            );
            return response;
        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("succes", false);
            erreur.put("erreur", "Erreur prédiction : " + e.getMessage());
            return erreur;
        }
    }

    /**
     * 📊 PRÉDICTION : Stats par type
     */
    public Map<String, Object> statsParType() {
        try {
            return restTemplate.getForObject(
                    pythonServiceUrl + "/prediction/stats-types",
                    Map.class
            );
        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("succes", false);
            erreur.put("erreur", e.getMessage());
            return erreur;
        }
    }
}