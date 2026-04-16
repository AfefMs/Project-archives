package com.archive.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodeBarre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String valeur;

    // ✅ Ajout (UML)
    private Date dateGeneration;

    @OneToOne
    @JoinColumn(name = "archive_id", unique = true)
    private Archive archive;
}