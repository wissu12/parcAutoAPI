package ma.srmbk.parc_auto.controller;

import ma.srmbk.parc_auto.dto.NotificationDto;
import ma.srmbk.parc_auto.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public NotificationDto.ListeDto mesNotifications() {
        return notificationService.mesNotifications();
    }

    @PatchMapping("/{id}/lue")
    public ResponseEntity<Void> marquerLue(@PathVariable String id) {
        notificationService.marquerLue(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/tout-lu")
    public ResponseEntity<Void> marquerToutesLues() {
        notificationService.marquerToutesLues();
        return ResponseEntity.noContent().build();
    }
}
