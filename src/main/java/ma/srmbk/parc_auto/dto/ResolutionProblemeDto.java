package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Le gestionnaire indique ce qui a été fait pour le problème signalé à la récupération. */
public record ResolutionProblemeDto(

        @NotBlank(message = "Indiquez ce qui a été fait pour résoudre le problème.")
        @Size(max = 500, message = "Le commentaire ne doit pas dépasser 500 caractères.")
        String commentaire
) {
}
