package com.archive.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.Date;
import java.util.List;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Archive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reference;
    private String titre;
    private String description;
    private Date dateCreation;
    private Boolean disponible;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @ManyToOne
    @JoinColumn(name = "type_id")
    private TypeArchive typeArchive;

    @ManyToOne
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    @OneToOne(mappedBy = "archive", cascade = CascadeType.ALL)
    private CodeBarre codeBarre;

    @OneToMany(mappedBy = "archive")
    private List<DemandeArchive> demandes;
    @OneToMany(mappedBy = "archive")
    @JsonIgnore
    private List<MouvementArchive> mouvements;
    @OneToMany(mappedBy = "archive", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<DocumentArchive> documents;
}