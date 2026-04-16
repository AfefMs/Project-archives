package com.archive.backend.dto;

import lombok.Data;

import java.util.Date;

@Data
public class CodeBarreDto {
    private Long id;
    private String valeur;
    private Date dateGeneration;

    private Long archiveId;
    private String archiveReference;
    private String archiveTitre;
}