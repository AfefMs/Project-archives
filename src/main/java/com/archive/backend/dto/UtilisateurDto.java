package com.archive.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UtilisateurDto {

    private Long id;
    private String nom;
    private String email;
    private Boolean actif;
    private Long roleId;

    // utilisé seulement pour recevoir le mot de passe
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String motDePasse;

}