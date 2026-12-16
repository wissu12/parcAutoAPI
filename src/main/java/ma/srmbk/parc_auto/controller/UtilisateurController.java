
package ma.srmbk.parc_auto.controller;

import jakarta.validation.Valid;
import ma.srmbk.parc_auto.dto.ActivationUtilisateurDto;
import ma.srmbk.parc_auto.dto.CreateUtilisateurDto;
import ma.srmbk.parc_auto.dto.ResetPasswordDto;
import ma.srmbk.parc_auto.dto.UpdateUtilisateurDto;
import ma.srmbk.parc_auto.dto.UtilisateurResponseDto;
import ma.srmbk.parc_auto.service.UtilisateurService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@PreAuthorize("hasRole('ADMIN')")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // Liste de tous les utilisateurs
    @GetMapping
    public ResponseEntity<List<UtilisateurResponseDto>> findAll() {
        return ResponseEntity.ok(utilisateurService.findAll());
    }

    // Consulter un utilisateur
    @GetMapping("/{id}")
    public ResponseEntity<UtilisateurResponseDto> findOne(
            @PathVariable String id) {
        return ResponseEntity.ok(utilisateurService.findOne(id));
    }

    // Créer un utilisateur
    @PostMapping
    public ResponseEntity<UtilisateurResponseDto> create(
            @Valid @RequestBody CreateUtilisateurDto dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(utilisateurService.create(dto));
    }

    // Modifier un utilisateur
    @PatchMapping("/{id}")
    public ResponseEntity<UtilisateurResponseDto> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateUtilisateurDto dto) {

        return ResponseEntity.ok(utilisateurService.update(id, dto));
    }

    // Activer ou désactiver un compte
    @PatchMapping("/{id}/activation")
    public ResponseEntity<UtilisateurResponseDto> changerActivation(
            @PathVariable String id,
            @Valid @RequestBody ActivationUtilisateurDto dto) {

        return ResponseEntity.ok(
                utilisateurService.changerActivation(id, dto.getActif())
        );
    }

    // Réinitialiser le mot de passe (mot de passe temporaire)
    @PatchMapping("/{id}/reset-password")
    public ResponseEntity<UtilisateurResponseDto> reinitialiserMotDePasse(
            @PathVariable String id,
            @Valid @RequestBody ResetPasswordDto dto,
            Authentication authentication) {

        return ResponseEntity.ok(
                utilisateurService.reinitialiserMotDePasse(
                        id, dto.passwordTemporaire(), authentication.getName())
        );
    }

    // Supprimer un utilisateur
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        utilisateurService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
