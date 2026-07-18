package com.archive.backend.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(JwtFilter jwtFilter,
                          CustomUserDetailsService customUserDetailsService) {
        this.jwtFilter = jwtFilter;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) ->
                                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"))
                        .accessDeniedHandler((req, res, e) ->
                                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden"))
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()

                        // ✅ 🤖 IA - Classification automatique (tous les rôles authentifiés)
                        .requestMatchers("/api/ai/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")

                        // ✅ Documents
                        .requestMatchers("/api/documents/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")

                        // ✅ Archives
                        .requestMatchers(HttpMethod.GET, "/api/archives/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")
                        .requestMatchers(HttpMethod.POST, "/api/archives/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE")
                        .requestMatchers(HttpMethod.PUT, "/api/archives/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE")
                        .requestMatchers(HttpMethod.DELETE, "/api/archives/**")
                        .hasRole("ADMIN")

                        // ✅ Demandes
                        .requestMatchers("/api/demandes/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")

                        // ✅ Notifications
                        .requestMatchers("/api/notifications/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")

                        // ✅ Code-barres (tous les rôles peuvent voir/scanner/imprimer)
                        .requestMatchers("/api/codebarres/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")

                        // ✅ Zones et Emplacements
                        .requestMatchers("/api/zones/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")
                        .requestMatchers("/api/emplacements/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")

                        // ✅ Types d'archive
                        .requestMatchers("/api/types-archive/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")

                        // ✅ Mouvements
                        .requestMatchers("/api/mouvements/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE")

                        // ✅ Utilisateurs
                        .requestMatchers(HttpMethod.GET, "/api/utilisateurs/**")
                        .hasAnyRole("ADMIN", "AGENT_ARCHIVE")

                        .requestMatchers(HttpMethod.POST, "/api/utilisateurs/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/api/utilisateurs/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/utilisateurs/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/ai-python/**").hasAnyRole("ADMIN", "AGENT_ARCHIVE", "EMPLOYE")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(jwtFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:*",
                "http://127.0.0.1:*"
        ));

        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        configuration.setAllowedHeaders(List.of(
                "Authorization", "Content-Type", "Accept", "Origin", "X-Requested-With"
        ));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}