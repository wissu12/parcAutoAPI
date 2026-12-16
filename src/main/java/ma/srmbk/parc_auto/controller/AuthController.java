
package ma.srmbk.parc_auto.controller;

import jakarta.validation.Valid;
import ma.srmbk.parc_auto.dto.AuthResponseDto;
import ma.srmbk.parc_auto.dto.ChangePasswordDto;
import ma.srmbk.parc_auto.dto.EntiteInscriptionDto;
import ma.srmbk.parc_auto.dto.InscriptionUtilisateurDto;
import ma.srmbk.parc_auto.dto.LoginDto;
import ma.srmbk.parc_auto.dto.UtilisateurResponseDto;
import ma.srmbk.parc_auto.service.AuthService;

import ma.srmbk.parc_auto.service.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UtilisateurService utilisateurService;

    public AuthController(
            AuthService authService,
            UtilisateurService utilisateurService
    ) {
        this.authService = authService;
        this.utilisateurService = utilisateurService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(
            @Valid @RequestBody LoginDto dto
    ) {
        AuthResponseDto response = authService.login(dto);
        return ResponseEntity.ok(response);
    }


    /**
     * Entités actives proposées dans le formulaire d'inscription (public).
     */
    @GetMapping("/entites")
    public ResponseEntity<List<EntiteInscriptionDto>> entitesInscription() {
        return ResponseEntity.ok(utilisateurService.listerEntitesInscription());
    }

    @PostMapping("/inscription")
    public ResponseEntity<UtilisateurResponseDto> inscription(
            @Valid @RequestBody InscriptionUtilisateurDto dto
    ) {
        UtilisateurResponseDto response = utilisateurService.inscription(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Changement du mot de passe de l'utilisateur connecté.
     */
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordDto dto
    ) {
        authService.changePassword(authentication.getName(), dto);

        return ResponseEntity.ok(Map.of(
                "message",
                "Mot de passe modifié avec succès."
        ));
    }

}
