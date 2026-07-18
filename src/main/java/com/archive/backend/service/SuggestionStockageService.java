package com.archive.backend.service;

import com.archive.backend.model.Archive;
import com.archive.backend.model.Emplacement;
import com.archive.backend.model.Zone;
import com.archive.backend.repository.ArchiveRepository;
import com.archive.backend.repository.EmplacementRepository;
import com.archive.backend.repository.ZoneRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 🗺️ SERVICE INTELLIGENT DE SUGGESTION DE STOCKAGE
 *
 * Utilise les VRAIES données de la base de données :
 * - Zones existantes (Zone.nom)
 * - Emplacements existants (Emplacement.code)
 * - Historique des archives (Archive.typeArchive, Archive.emplacement)
 *
 * Algorithme :
 * 1. Récupère les archives déjà classées du même type
 * 2. Trouve la zone majoritaire pour ce type
 * 3. Suggère un emplacement libre dans cette zone
 * 4. Si aucun historique → première zone disponible
 */
@Service
public class SuggestionStockageService {

    private final ZoneRepository zoneRepository;
    private final EmplacementRepository emplacementRepository;
    private final ArchiveRepository archiveRepository;

    public SuggestionStockageService(
            ZoneRepository zoneRepository,
            EmplacementRepository emplacementRepository,
            ArchiveRepository archiveRepository
    ) {
        this.zoneRepository = zoneRepository;
        this.emplacementRepository = emplacementRepository;
        this.archiveRepository = archiveRepository;
    }

    /**
     * 🎯 MÉTHODE PRINCIPALE : Suggère zone + emplacement RÉELS
     */
    public Map<String, Object> suggererStockage(String typeArchive) {
        Map<String, Object> resultat = new HashMap<>();

        try {
            System.out.println("🗺️ Recherche suggestion stockage pour : " + typeArchive);

            // 1. Récupérer toutes les zones EXISTANTES en BDD
            List<Zone> zonesExistantes = zoneRepository.findAll();
            System.out.println("📊 Zones en BDD : " + zonesExistantes.size());

            if (zonesExistantes.isEmpty()) {
                resultat.put("succes", false);
                resultat.put("message", "❌ Aucune zone n'est créée en base de données");
                return resultat;
            }

            // 2. Trouver la meilleure zone pour ce type
            Zone zoneSuggeree = trouverZoneOptimale(typeArchive, zonesExistantes);
            System.out.println("✅ Zone suggérée : " + zoneSuggeree.getNom());

            // 3. Trouver un emplacement LIBRE dans cette zone
            Emplacement emplacementLibre = trouverEmplacementLibre(zoneSuggeree);
            System.out.println("✅ Emplacement suggéré : " +
                    (emplacementLibre != null ? emplacementLibre.getCode() : "Aucun"));

            // 4. Calculer confiance et statistiques
            int confiance = calculerConfiance(typeArchive, zoneSuggeree);
            Map<String, Object> stats = calculerStatistiques(typeArchive);
            String justification = genererJustification(typeArchive, zoneSuggeree, stats);

            // 5. Construire la réponse
            resultat.put("succes", true);
            resultat.put("type_archive", typeArchive);
            resultat.put("zone_suggeree", zoneSuggeree.getNom());
            resultat.put("zone_id", zoneSuggeree.getId());

            if (emplacementLibre != null) {
                resultat.put("emplacement_suggere", emplacementLibre.getCode());
                resultat.put("emplacement_id", emplacementLibre.getId());
                resultat.put("emplacement_disponible", true);
            } else {
                resultat.put("emplacement_suggere", "⚠️ Pas d'emplacement libre");
                resultat.put("emplacement_disponible", false);
            }

            resultat.put("justification", justification);
            resultat.put("statistiques", stats);
            resultat.put("confiance_suggestion", confiance);
            resultat.put("message", String.format(
                    "📍 Rangez ce document en Zone %s, Emplacement %s",
                    zoneSuggeree.getNom(),
                    emplacementLibre != null ? emplacementLibre.getCode() : "à définir"
            ));

        } catch (Exception e) {
            System.err.println("❌ Erreur suggestion stockage : " + e.getMessage());
            e.printStackTrace();
            resultat.put("succes", false);
            resultat.put("erreur", "Erreur : " + e.getMessage());
        }

        return resultat;
    }

    /**
     * 🔍 Trouve la zone optimale (majoritaire ou première)
     */
    private Zone trouverZoneOptimale(String typeArchive, List<Zone> zonesExistantes) {
        // Récupérer toutes les archives déjà classées de ce type
        List<Archive> archivesDuType = archiveRepository.findAll().stream()
                .filter(a -> a.getTypeArchive() != null
                        && a.getTypeArchive().getLibelle() != null
                        && a.getTypeArchive().getLibelle().equalsIgnoreCase(typeArchive))
                .collect(Collectors.toList());

        System.out.println("📊 Archives existantes de type '" + typeArchive + "' : " + archivesDuType.size());

        // Cas 1 : Aucun historique → première zone disponible
        if (archivesDuType.isEmpty()) {
            System.out.println("ℹ️ Aucun historique, zone par défaut : " + zonesExistantes.get(0).getNom());
            return zonesExistantes.get(0);
        }

        // Cas 2 : Compter les archives par zone
        Map<Long, Long> compteurParZone = new HashMap<>();
        for (Archive a : archivesDuType) {
            if (a.getEmplacement() != null && a.getEmplacement().getZone() != null) {
                Long zoneId = a.getEmplacement().getZone().getId();
                compteurParZone.merge(zoneId, 1L, Long::sum);
            }
        }

        if (compteurParZone.isEmpty()) {
            return zonesExistantes.get(0);
        }

        // Trouver la zone majoritaire
        Long zoneIdMax = compteurParZone.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(zonesExistantes.get(0).getId());

        return zonesExistantes.stream()
                .filter(z -> z.getId().equals(zoneIdMax))
                .findFirst()
                .orElse(zonesExistantes.get(0));
    }

    /**
     * 🔍 Trouve un emplacement libre dans la zone
     */
    private Emplacement trouverEmplacementLibre(Zone zone) {
        // Récupérer tous les emplacements de cette zone
        List<Emplacement> emplacements = emplacementRepository.findAll().stream()
                .filter(e -> e.getZone() != null && e.getZone().getId().equals(zone.getId()))
                .collect(Collectors.toList());

        System.out.println("📊 Emplacements dans zone '" + zone.getNom() + "' : " + emplacements.size());

        if (emplacements.isEmpty()) {
            return null;
        }

        // Prendre l'emplacement avec le MOINS d'archives (le plus libre)
        Emplacement meilleurEmplacement = null;
        long minArchives = Long.MAX_VALUE;

        List<Archive> toutesArchives = archiveRepository.findAll();

        for (Emplacement emp : emplacements) {
            long nbArchives = toutesArchives.stream()
                    .filter(a -> a.getEmplacement() != null
                            && a.getEmplacement().getId().equals(emp.getId()))
                    .count();

            if (nbArchives < minArchives) {
                minArchives = nbArchives;
                meilleurEmplacement = emp;
            }
        }

        return meilleurEmplacement;
    }

    /**
     * 📊 Statistiques pour ce type d'archive
     */
    private Map<String, Object> calculerStatistiques(String typeArchive) {
        Map<String, Object> stats = new HashMap<>();

        List<Archive> archivesDuType = archiveRepository.findAll().stream()
                .filter(a -> a.getTypeArchive() != null
                        && a.getTypeArchive().getLibelle() != null
                        && a.getTypeArchive().getLibelle().equalsIgnoreCase(typeArchive))
                .collect(Collectors.toList());

        stats.put("total", archivesDuType.size());

        Map<String, Integer> parZone = new HashMap<>();
        for (Archive a : archivesDuType) {
            if (a.getEmplacement() != null && a.getEmplacement().getZone() != null) {
                String zoneName = a.getEmplacement().getZone().getNom();
                parZone.merge(zoneName, 1, Integer::sum);
            }
        }

        stats.put("par_zone", parZone);
        return stats;
    }

    /**
     * 📊 Calcule la confiance basée sur l'historique
     */
    private int calculerConfiance(String typeArchive, Zone zoneSuggeree) {
        List<Archive> archivesDuType = archiveRepository.findAll().stream()
                .filter(a -> a.getTypeArchive() != null
                        && a.getTypeArchive().getLibelle() != null
                        && a.getTypeArchive().getLibelle().equalsIgnoreCase(typeArchive))
                .collect(Collectors.toList());

        if (archivesDuType.isEmpty()) {
            return 60; // Confiance par défaut si pas d'historique
        }

        long dansZoneSuggeree = archivesDuType.stream()
                .filter(a -> a.getEmplacement() != null
                        && a.getEmplacement().getZone() != null
                        && a.getEmplacement().getZone().getId().equals(zoneSuggeree.getId()))
                .count();

        int confiance = (int) ((dansZoneSuggeree * 100.0) / archivesDuType.size());
        return Math.max(60, Math.min(100, confiance));
    }

    /**
     * 📝 Génère la justification
     */
    private String genererJustification(String typeArchive, Zone zone, Map<String, Object> stats) {
        int total = (int) stats.get("total");

        if (total == 0) {
            return String.format(
                    "📊 Aucune archive de type '%s' n'a encore été classée. Zone %s suggérée par défaut.",
                    typeArchive, zone.getNom()
            );
        }

        return String.format(
                "📊 Sur %d archives de type '%s' déjà classées, la Zone %s est la plus utilisée.",
                total, typeArchive, zone.getNom()
        );
    }
}