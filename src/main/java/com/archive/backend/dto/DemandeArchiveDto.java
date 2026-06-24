package com.archive.backend.dto;

import lombok.Data;
import java.util.Date;

@Data
public class DemandeArchiveDto {

    private Long id;

    private Date dateDemande;

    private String statut;

    private Long archiveId;

    private Long demandeurId;

    // ✅ nouveaux champs
    private String description;

    private Date dateRetourPrevue;
}