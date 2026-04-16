package com.archive.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MouvementArchive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String typeMouvement;
    private Date dateMouvement;

    @ManyToOne
    @JoinColumn(name = "archive_id")
    private Archive archive;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur agent;
}