package com.archive.backend.controller;

import com.archive.backend.dto.NotificationDto;
import com.archive.backend.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    // ✅ filtrage selon rôle via token
    @GetMapping
    public Page<NotificationDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Authentication authentication
    ) {
        return service.findAllForUser(authentication.getName(), page, size);
    }

    @PostMapping
    public NotificationDto create(@RequestBody NotificationDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}/read")
    public NotificationDto markAsRead(@PathVariable Long id, Authentication authentication) {
        return service.markAsRead(id, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // ═══════════════════════════════════════════════════
    // 🆕 NOUVEAU : Test manuel notifications de retard
    // ═══════════════════════════════════════════════════

    /**
     * 🧪 Déclencher MANUELLEMENT la vérification des retards
     *
     * URL : GET http://localhost:8081/api/notifications/verifier-retards
     */
    @GetMapping("/verifier-retards")
    public Map<String, Object> verifierRetardsManuel() {
        return service.verifierRetardsArchives();
    }
}