package ma.srmbk.parc_auto.controller;

import jakarta.validation.Valid;
import ma.srmbk.parc_auto.dto.AbsenceDto;
import ma.srmbk.parc_auto.dto.AccepterDemandeDto;
import ma.srmbk.parc_auto.dto.CompteursDemandesDto;
import ma.srmbk.parc_auto.dto.CompteursHistoriqueDto;
import ma.srmbk.parc_auto.dto.CreateDemandeDto;
import ma.srmbk.parc_auto.dto.DecisionDemandeDto;
import ma.srmbk.parc_auto.dto.DemandeResponseDto;
import ma.srmbk.parc_auto.dto.ListDemandesDto;
import ma.srmbk.parc_auto.dto.PageDemandeResponseDto;
import ma.srmbk.parc_auto.dto.ProfilValidationDto;
import ma.srmbk.parc_auto.dto.VehiculeDisponibleDto;
import ma.srmbk.parc_auto.service.DemandeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demandes")
@PreAuthorize("isAuthenticated()")
public class DemandeController {

    private final DemandeService demandeService;

    public DemandeController(DemandeService demandeService) {
        this.demandeService = demandeService;
    }

    // ===================== Agent =====================

    @PostMapping
    public ResponseEntity<DemandeResponseDto> create(@Valid @RequestBody CreateDemandeDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(demandeService.create(dto));
    }

    @GetMapping("/mes-demandes")
    public ResponseEntity<PageDemandeResponseDto> mesDemandes(
            @Valid @ModelAttribute ListDemandesDto filtre) {
        return ResponseEntity.ok(demandeService.mesDemandes(filtre));
    }

    @GetMapping("/compteurs")
    public ResponseEntity<CompteursDemandesDto> compteurs() {
        return ResponseEntity.ok(demandeService.compteurs());
    }

    // Types proposés dans « Type de véhicule souhaité » : genres présents dans le parc
    @GetMapping("/types-vehicule")
    public ResponseEntity<List<String>> typesVehicule() {
        return ResponseEntity.ok(demandeService.typesVehicule());
    }

    @PatchMapping("/{id}/annuler")
    public ResponseEntity<DemandeResponseDto> annuler(@PathVariable String id) {
        return ResponseEntity.ok(demandeService.annuler(id));
    }

    // ============== Responsable d'entité ==============

    @GetMapping("/profil-validation")
    public ResponseEntity<ProfilValidationDto> profilValidation() {
        return ResponseEntity.ok(demandeService.profilValidation());
    }

    @GetMapping("/a-valider")
    public ResponseEntity<PageDemandeResponseDto> aValider(
            @Valid @ModelAttribute ListDemandesDto filtre) {
        return ResponseEntity.ok(demandeService.aValider(filtre));
    }

    @PatchMapping("/{id}/valider")
    public ResponseEntity<DemandeResponseDto> valider(
            @PathVariable String id,
            @Valid @RequestBody(required = false) DecisionDemandeDto dto) {
        return ResponseEntity.ok(demandeService.valider(id, dto));
    }

    @PatchMapping("/{id}/refuser")
    public ResponseEntity<DemandeResponseDto> refuser(
            @PathVariable String id,
            @Valid @RequestBody DecisionDemandeDto dto) {
        return ResponseEntity.ok(demandeService.refuser(id, dto));
    }

    @PatchMapping("/absence")
    public ResponseEntity<ProfilValidationDto> changerAbsence(@Valid @RequestBody AbsenceDto dto) {
        return ResponseEntity.ok(demandeService.changerAbsence(dto));
    }

    // ================== Gestionnaire ==================

    @GetMapping("/a-traiter")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public ResponseEntity<PageDemandeResponseDto> aTraiter(
            @Valid @ModelAttribute ListDemandesDto filtre) {
        return ResponseEntity.ok(demandeService.aTraiter(filtre));
    }

    @GetMapping("/{id}/vehicules-disponibles")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public ResponseEntity<List<VehiculeDisponibleDto>> vehiculesDisponibles(
            @PathVariable String id,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(demandeService.vehiculesDisponibles(id, search));
    }

    @PatchMapping("/{id}/accepter")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public ResponseEntity<DemandeResponseDto> accepter(
            @PathVariable String id,
            @Valid @RequestBody AccepterDemandeDto dto) {
        return ResponseEntity.ok(demandeService.accepter(id, dto));
    }

    // Historique des traitements : décisions du responsable ou du gestionnaire connecté
    @GetMapping("/historique-traitement")
    public ResponseEntity<PageDemandeResponseDto> historiqueTraitement(
            @Valid @ModelAttribute ListDemandesDto filtre) {
        return ResponseEntity.ok(demandeService.historiqueTraitement(filtre));
    }

    @GetMapping("/historique-traitement/compteurs")
    public ResponseEntity<CompteursHistoriqueDto> compteursHistorique() {
        return ResponseEntity.ok(demandeService.compteursHistorique());
    }

    // ===================== Commun =====================

    @GetMapping("/{id}")
    public ResponseEntity<DemandeResponseDto> findOne(@PathVariable String id) {
        return ResponseEntity.ok(demandeService.findOne(id));
    }
}