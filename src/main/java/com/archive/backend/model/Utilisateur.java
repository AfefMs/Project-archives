package com.archive.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Column(unique = true)
    private String email;

    private String motDePasse;

    private Boolean actif;

    @ManyToOne
    @JoinColumn(name = "role_id")
    private Role role;

    @OneToMany(mappedBy = "demandeur")
    private List<DemandeArchive> demandes;

    @OneToMany(mappedBy = "agent")
    private List<MouvementArchive> mouvements;

    @OneToMany(mappedBy = "utilisateur")   // ✅ correction ici
    @JsonIgnore
    private List<Notification> notifications;
}