
package ma.srmbk.parc_auto.controller;

import jakarta.validation.Valid;
import ma.srmbk.parc_auto.dto.CreateVehiculeDto;
import ma.srmbk.parc_auto.dto.ListVehiculesDto;
import ma.srmbk.parc_auto.dto.PageVehiculeResponseDto;
import ma.srmbk.parc_auto.dto.UpdateVehiculeDto;
import ma.srmbk.parc_auto.dto.VehiculeResponseDto;
import ma.srmbk.parc_auto.service.VehiculeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
public class VehiculeController {

    private final VehiculeService vehiculeService;

    public VehiculeController(VehiculeService vehiculeService) {
        this.vehiculeService = vehiculeService;
    }

    /**
     * Liste des véhicules avec recherche, filtres, tri et pagination.
     */
    @GetMapping
    public ResponseEntity<PageVehiculeResponseDto> list(
            @Valid @ModelAttribute ListVehiculesDto filtre
    ) {
        return ResponseEntity.ok(vehiculeService.list(filtre));
    }

    /**
     * Liste des localités accessibles à l'utilisateur connecté.
     */
    @GetMapping("/localites")
    public ResponseEntity<List<VehiculeResponseDto.LocaliteResumeDto>> listLocalites() {

        return ResponseEntity.ok(vehiculeService.listLocalites());
    }

    /**
     * Consulter un véhicule.
     */
    @GetMapping("/{id}")
    public ResponseEntity<VehiculeResponseDto> findOne(
            @PathVariable String id
    ) {
        return ResponseEntity.ok(vehiculeService.findOne(id));
    }

    /**
     * Ajouter un véhicule.
     */
    @PostMapping
    public ResponseEntity<VehiculeResponseDto> create(
            @Valid @RequestBody CreateVehiculeDto dto
    ) {
        VehiculeResponseDto response = vehiculeService.create(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Modifier un véhicule.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<VehiculeResponseDto> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateVehiculeDto dto
    ) {
        return ResponseEntity.ok(
                vehiculeService.update(id, dto)
        );
    }

    /**
     * Supprimer un véhicule sans historique d'attributions.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(
            @PathVariable String id
    ) {
        vehiculeService.remove(id);

        return ResponseEntity.noContent().build();
    }
}
