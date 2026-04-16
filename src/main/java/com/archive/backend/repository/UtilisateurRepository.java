package com.archive.backend.repository;

import com.archive.backend.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    // ✅ pour notifier ADMIN + AGENT_ARCHIVE
    List<Utilisateur> findByRole_LibelleIn(List<String> libelles);
}