package com.archive.backend;

import com.archive.backend.model.Role;
import com.archive.backend.model.Utilisateur;
import com.archive.backend.repository.RoleRepository;
import com.archive.backend.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableScheduling
public class ArchiveManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArchiveManagementApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(RoleRepository roleRepository,
                               UtilisateurRepository utilisateurRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {

            // 1) Création des rôles s'ils n'existent pas
            Role adminRole = roleRepository.findByLibelleIgnoreCase("ADMIN")
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setLibelle("ADMIN");
                        return roleRepository.save(r);
                    });

            roleRepository.findByLibelleIgnoreCase("AGENT_ARCHIVE")
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setLibelle("AGENT_ARCHIVE");
                        return roleRepository.save(r);
                    });

            roleRepository.findByLibelleIgnoreCase("EMPLOYE")
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setLibelle("EMPLOYE");
                        return roleRepository.save(r);
                    });

            // 2) Création de l'utilisateur admin s'il n'existe pas
            String email = "admin@archive.com";
            String password = "1234";

            if (!utilisateurRepository.existsByEmailIgnoreCase(email)) {
                Utilisateur admin = new Utilisateur();
                admin.setNom("Admin");
                admin.setEmail(email.toLowerCase());
                admin.setMotDePasse(passwordEncoder.encode(password));
                admin.setActif(true);
                admin.setRole(adminRole);

                utilisateurRepository.save(admin);

                System.out.println("✅ Admin créé : " + email + " / " + password);
            } else {
                System.out.println("ℹ Admin déjà existant.");
            }
        };
    }
}