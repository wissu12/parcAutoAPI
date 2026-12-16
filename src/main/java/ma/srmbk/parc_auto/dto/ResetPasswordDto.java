package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Réinitialisation du mot de passe par l'administrateur :
 * un mot de passe temporaire, à changer à la prochaine connexion.
 */
public record ResetPasswordDto(
        @NotBlank(message = "Le mot de passe temporaire est obligatoire.")
        @Size(min = 8, max = 72, message = "Le mot de passe temporaire doit contenir entre 8 et 72 caractères.")
        String passwordTemporaire
) {
}
