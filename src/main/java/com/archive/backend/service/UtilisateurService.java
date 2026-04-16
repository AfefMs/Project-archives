package com.archive.backend.service;

import com.archive.backend.dto.UtilisateurDto;
import com.archive.backend.model.Role;
import com.archive.backend.model.Utilisateur;
import com.archive.backend.repository.RoleRepository;
import com.archive.backend.repository.UtilisateurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class UtilisateurService {

    private final UtilisateurRepository repository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // ✅ règles mot de passe
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final Pattern HAS_SPECIAL_CHAR = Pattern.compile(".*[^a-zA-Z0-9].*");

    public UtilisateurService(UtilisateurRepository repository,
                              RoleRepository roleRepository,
                              PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<UtilisateurDto> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable).map(this::convertToDto);
    }

    public UtilisateurDto save(UtilisateurDto dto) {

        String email = dto.getEmail() == null ? "" : dto.getEmail().trim().toLowerCase();

        if (repository.existsByEmailIgnoreCase(email)) {
            throw new RuntimeException("Email déjà utilisé");
        }

        // ✅ mot de passe obligatoire à la création
        validatePassword(dto.getMotDePasse(), true);

        Utilisateur user = new Utilisateur();
        user.setEmail(email);
        user.setNom(dto.getNom());
        user.setActif(dto.getActif() != null ? dto.getActif() : true);

        user.setMotDePasse(passwordEncoder.encode(dto.getMotDePasse()));

        if (dto.getRoleId() != null) {
            Role role = roleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new RuntimeException("Rôle introuvable"));
            user.setRole(role);
        }

        Utilisateur saved = repository.save(user);
        return convertToDto(saved);
    }

    public UtilisateurDto update(Long id, UtilisateurDto dto) {

        Utilisateur user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        String newEmail = dto.getEmail() == null ? "" : dto.getEmail().trim().toLowerCase();

        // ✅ empêcher doublon email si email modifié
        if (!newEmail.equalsIgnoreCase(user.getEmail())
                && repository.existsByEmailIgnoreCase(newEmail)) {
            throw new RuntimeException("Email déjà utilisé");
        }

        user.setNom(dto.getNom());
        user.setActif(dto.getActif() != null ? dto.getActif() : user.getActif());
        user.setEmail(newEmail);

        // ✅ mot de passe : seulement si fourni
        if (dto.getMotDePasse() != null && !dto.getMotDePasse().trim().isEmpty()) {
            validatePassword(dto.getMotDePasse(), false);
            user.setMotDePasse(passwordEncoder.encode(dto.getMotDePasse()));
        }

        if (dto.getRoleId() != null) {
            Role role = roleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new RuntimeException("Rôle introuvable"));
            user.setRole(role);
        }

        Utilisateur updated = repository.save(user);
        return convertToDto(updated);
    }

    // ✅ Validation mot de passe
    private void validatePassword(String password, boolean required) {
        if (password == null || password.trim().isEmpty()) {
            if (required) {
                throw new RuntimeException("Mot de passe obligatoire");
            }
            return;
        }

        String pwd = password.trim();

        if (pwd.length() < MIN_PASSWORD_LENGTH) {
            throw new RuntimeException("Mot de passe doit contenir au moins 8 caractères");
        }

        if (!HAS_SPECIAL_CHAR.matcher(pwd).matches()) {
            throw new RuntimeException("Mot de passe doit contenir au moins 1 caractère spécial (ex: !@#$...)");
        }
    }

    private UtilisateurDto convertToDto(Utilisateur user) {
        UtilisateurDto dto = new UtilisateurDto();
        dto.setId(user.getId());
        dto.setNom(user.getNom());
        dto.setEmail(user.getEmail());
        dto.setActif(user.getActif());
        if (user.getRole() != null) {
            dto.setRoleId(user.getRole().getId());
        }
        return dto;
    }
}