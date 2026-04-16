package com.archive.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentArchive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomFichier;

    private String typeFichier;

    private String cheminFichier;

    private Long taille;

    @ManyToOne
    @JoinColumn(name = "archive_id")
    @JsonIgnore
    private Archive archive;
}