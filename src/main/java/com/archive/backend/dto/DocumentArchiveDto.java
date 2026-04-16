package com.archive.backend.dto;

import lombok.Data;

@Data
public class DocumentArchiveDto {

    private Long id;
    private String nomFichier;
    private String typeFichier;
    private String cheminFichier;
    private Long taille;
}