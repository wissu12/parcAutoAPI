package ma.srmbk.parc_auto.controller;

import jakarta.validation.Valid;
import ma.srmbk.parc_auto.dto.ControleEtatDto;
import ma.srmbk.parc_auto.dto.ControleRetourDto;
import ma.srmbk.parc_auto.dto.MissionDto;
import ma.srmbk.parc_auto.dto.ResolutionProblemeDto;
import ma.srmbk.parc_auto.dto.SuiviProblemeDto;
import ma.srmbk.parc_auto.dto.SaisieEtatDto;
import ma.srmbk.parc_auto.dto.TableauGestionnaireDto;
import ma.srmbk.parc_auto.dto.VehiculeFicheDto;
import ma.srmbk.parc_auto.entity.enums.StatutDemande;
import ma.srmbk.parc_auto.service.MissionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/missions")
@PreAuthorize("isAuthenticated()")
public class MissionController {

    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    // ---------- État des véhicules (gestionnaire) ----------

    /** Historique des contrôles d'état (départs et retours), dates facultatives (yyyy-MM-dd). */
    @GetMapping("/controles")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE')")
    public List<ControleEtatDto> controles(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au
    ) {
        return missionService.controles(du, au);
    }

    // ---------- Agent ----------

    @GetMapping("/mes-missions")
    public List<MissionDto> mesMissions() {
        return missionService.mesMissions();
    }

    @GetMapping("/{id}")
    public MissionDto findOne(@PathVariable String id) {
        return missionService.findOne(id);
    }

    @PostMapping(value = "/{id}/depart", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MissionDto depart(
            @PathVariable String id,
            @Valid @RequestPart("data") SaisieEtatDto data,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos
    ) {
        return missionService.saisirDepart(id, data, photos);
    }

    @PostMapping(value = "/{id}/retour", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MissionDto retour(
            @PathVariable String id,
            @Valid @RequestPart("data") SaisieEtatDto data,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos
    ) {
        return missionService.saisirRetour(id, data, photos);
    }

    @GetMapping("/photos/{photoId}")
    public ResponseEntity<byte[]> photo(@PathVariable String photoId) {
        MissionService.PhotoContenu photo = missionService.photo(photoId);
        return ResponseEntity.ok()
                .contentType(photo.type())
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePrivate())
                .body(photo.contenu());
    }

    // ---------- Gestionnaire ----------

    @GetMapping("/retours-a-controler")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public List<MissionDto> retoursAControler(
            @RequestParam(required = false, defaultValue = "EN_ATTENTE") String etat,
            @RequestParam(required = false) String search
    ) {
        return missionService.retoursAControler(etat, search);
    }

    @GetMapping("/problemes")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public List<MissionDto> problemesSignales(
            @RequestParam(required = false, defaultValue = "EN_ATTENTE") String etat,
            @RequestParam(required = false) String search
    ) {
        return missionService.problemesSignales(etat, search);
    }

    /** Historique complet d'un problème : agent et gestionnaire de la mission. */
    @GetMapping("/{id}/probleme/suivi")
    public List<SuiviProblemeDto> suiviProbleme(@PathVariable String id) {
        return missionService.suiviProbleme(id);
    }

    @PostMapping("/{id}/probleme/suivi")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public List<SuiviProblemeDto> ajouterSuivi(@PathVariable String id, @Valid @RequestBody ResolutionProblemeDto dto) {
        return missionService.ajouterSuivi(id, dto);
    }

    @PostMapping("/{id}/probleme/resolution")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public MissionDto resoudreProbleme(@PathVariable String id, @Valid @RequestBody ResolutionProblemeDto dto) {
        return missionService.resoudreProbleme(id, dto);
    }

    @GetMapping("/historique")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public List<MissionDto> historique(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) StatutDemande statut
    ) {
        return missionService.historique(search, statut);
    }

    @PostMapping("/{id}/controle")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public MissionDto controler(@PathVariable String id, @Valid @RequestBody ControleRetourDto dto) {
        return missionService.controler(id, dto);
    }

    @GetMapping("/vehicules/{vehiculeId}/fiche")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public VehiculeFicheDto ficheVehicule(@PathVariable String vehiculeId) {
        return missionService.ficheVehicule(vehiculeId);
    }

    @DeleteMapping("/dommages/{dommageId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public ResponseEntity<Void> supprimerDommage(@PathVariable String dommageId) {
        missionService.supprimerDommage(dommageId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tableau-gestionnaire")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTIONNAIRE')")
    public TableauGestionnaireDto tableauGestionnaire(@RequestParam(required = false) Integer periode) {
        return missionService.tableauGestionnaire(periode);
    }
}
