package com.archive.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemandeArchive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Date dateDemande;

    private String statut; // EN_ATTENTE, VALIDEE, REFUSEE, RENDUE

    @Column(length = 1000)
    private String description;

    // ✅ date retour prévue
    private Date dateRetourPrevue;

    // ⭐ NOUVEAU : date à laquelle l'archive a été VRAIMENT rendue
    private Date dateRetourReel;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur demandeur;

    @ManyToOne
    @JoinColumn(name = "archive_id")
    private Archive archive;
}