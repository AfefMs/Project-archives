package com.archive.backend.dto;

import lombok.Data;

@Data
public class DashboardStatsDto {

    private long totalArchives;
    private long archivesDisponibles;
    private long demandesEnAttente;
    private long notificationsNonLues;
    private long totalUtilisateurs;
    private long totalMouvements;

}