package com.archive.backend.dto;

import lombok.Data;

import java.util.Date;

@Data
public class MouvementArchiveDto {

    private Long id;
    private String typeMouvement;
    private Date dateMouvement;

    private Long archiveId;
    private String archiveReference;
    private String archiveTitre;

    private Long agentId;
    private String agentNom;
}