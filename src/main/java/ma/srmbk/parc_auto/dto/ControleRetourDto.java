package ma.srmbk.parc_auto.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.srmbk.parc_auto.entity.enums.StatutVerification;

import java.util.List;

/**
 * Contrôle du retour par le gestionnaire : décision, commentaire
 * (obligatoire en cas d'anomalie), dommages non déclarés, mise en maintenance.
 */
public record ControleRetourDto(

        @NotNull(message = "Choisissez la décision : retour conforme ou anomalie.")
        StatutVerification decision,

        @Size(max = 500, message = "Le commentaire ne doit pas dépasser 500 caractères.")
        String commentaire,

        boolean miseEnMaintenance,

        @Size(max = 30, message = "Trop de dommages ajoutés.")
        @Valid List<SaisieEtatDto.DommageSaisi> dommagesAjoutes
) {
}
