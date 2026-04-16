package com.archive.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;

    private Date dateNotification;   // renommé de dateEnvoi → cohérent avec DTO

    private Boolean lu;               // renommé de lue → cohérent avec DTO

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;  // renommé de destinataire → cohérent avec Service / DTO
}