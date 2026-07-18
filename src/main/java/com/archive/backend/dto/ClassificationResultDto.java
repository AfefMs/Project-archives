package com.archive.backend.dto;

import lombok.Data;

import java.util.List;

/**
 * 📊 Résultat de la classification IA
 */
@Data
public class ClassificationResultDto {

    /** Code interne du type suggéré (ex: "FACTURE") */
    private String typeSuggere;

    /** Libellé humain du type (ex: "Facture") */
    private String libelleLisible;

    /** ID du TypeArchive dans la BDD (pour lier automatiquement) */
    private Long typeArchiveId;

    /** Pourcentage de confiance (0 à 100) */
    private int confiance;

    /** Score brut obtenu */
    private int score;

    /** Liste des mots-clés détectés dans le texte */
    private List<String> motsClesDetectes;

    /** Message explicatif pour l'utilisateur */
    private String message;
}