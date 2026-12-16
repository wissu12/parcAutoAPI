package ma.srmbk.parc_auto.controller;

import jakarta.validation.Valid;
import ma.srmbk.parc_auto.dto.CreateLocaliteDto;
import ma.srmbk.parc_auto.dto.GestionnaireResponseDto;
import ma.srmbk.parc_auto.dto.LocaliteResponseDto;
import ma.srmbk.parc_auto.dto.UpdateLocaliteDto;
import ma.srmbk.parc_auto.service.LocaliteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/localites")
public class LocaliteController {

    private final LocaliteService localiteService;

    public LocaliteController(LocaliteService localiteService) {
        this.localiteService = localiteService;
    }


    // Tous les utilisateurs connectés
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public ResponseEntity<List<LocaliteResponseDto>> findAll() {
        return ResponseEntity.ok(localiteService.findAll());
    }

    // Tous les utilisateurs connectés
    @GetMapping("/gestionnaires")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public ResponseEntity<List<GestionnaireResponseDto>> findGestionnaires() {
        return ResponseEntity.ok(localiteService.findGestionnaires());
    }

    // ADMIN uniquement
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LocaliteResponseDto> create(
            @Valid @RequestBody CreateLocaliteDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(localiteService.create(dto));
    }

    // ADMIN uniquement
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LocaliteResponseDto> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateLocaliteDto dto) {

        verifierUuid(id);
        return ResponseEntity.ok(localiteService.update(id, dto));
    }

    // ADMIN uniquement
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> remove(@PathVariable String id) {

        verifierUuid(id);
        localiteService.remove(id);
        return ResponseEntity.noContent().build();
    }

    private void verifierUuid(String id) {
        try {
            UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identifiant UUID invalide."
            );
        }
    }
}
