package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.Size;

/**
 * Décision sur une demande (valider ou refuser).
 * Le commentaire est obligatoire pour un refus : le service le vérifie.
 */
public record DecisionDemandeDto(

        @Size(max = 500)
        String commentaire
) {
}