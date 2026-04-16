package com.archive.backend.security;

import com.archive.backend.model.Utilisateur;
import com.archive.backend.repository.UtilisateurRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        String normalizedEmail = email.trim().toLowerCase();

        Utilisateur utilisateur = utilisateurRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Utilisateur non trouvé"));

        if (utilisateur.getActif() == null || !utilisateur.getActif()) {
            throw new UsernameNotFoundException("Compte désactivé");
        }

        if (utilisateur.getRole() == null || utilisateur.getRole().getLibelle() == null) {
            throw new UsernameNotFoundException("Rôle non défini");
        }

        String role = utilisateur.getRole().getLibelle();

        return new User(
                utilisateur.getEmail(),
                utilisateur.getMotDePasse(),
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }
}