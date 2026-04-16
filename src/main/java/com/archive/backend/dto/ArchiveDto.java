package com.archive.backend.dto;

import lombok.Data;

@Data
public class ArchiveDto {

    private Long id;
    private String reference;
    private String titre;
    private String description;
    private Boolean disponible;

    private Long typeArchiveId;
    private Long emplacementId;

    // nouveau champ pour afficher la valeur du code-barres
    private String codeBarreValeur;
}