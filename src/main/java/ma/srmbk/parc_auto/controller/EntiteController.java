
package ma.srmbk.parc_auto.controller;

import jakarta.validation.Valid;

import ma.srmbk.parc_auto.dto.CreateEntiteDto;
import ma.srmbk.parc_auto.dto.EntiteResponseDto;
import ma.srmbk.parc_auto.dto.UpdateEntiteDto;
import ma.srmbk.parc_auto.service.EntiteService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entites")
// Écriture : ADMIN. Lecture (entités, organigramme) : ADMIN et GESTIONNAIRE.
@PreAuthorize("hasRole('ADMIN')")
public class EntiteController {

    private final EntiteService entiteService;

    public EntiteController(EntiteService entiteService) {
        this.entiteService = entiteService;
    }

    // GET /api/entites
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public ResponseEntity<List<EntiteResponseDto>> findAll() {

        return ResponseEntity.ok(entiteService.findAll());
    }

    // GET /api/entites/{id}
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public ResponseEntity<EntiteResponseDto> findOne(
            @PathVariable String id
    ) {

        return ResponseEntity.ok(entiteService.findOne(id));
    }

    // POST /api/entites
    @PostMapping
    public ResponseEntity<EntiteResponseDto> create(
            @Valid @RequestBody CreateEntiteDto dto
    ) {

        EntiteResponseDto response = entiteService.create(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // PATCH /api/entites/{id}
    @PatchMapping("/{id}")
    public ResponseEntity<EntiteResponseDto> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateEntiteDto dto
    ) {

        return ResponseEntity.ok(entiteService.update(id, dto));
    }

    // DELETE /api/entites/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(
            @PathVariable String id
    ) {

        entiteService.remove(id);

        return ResponseEntity.noContent().build();
    }
}
