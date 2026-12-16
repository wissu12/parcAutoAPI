package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * « Accepter avec… » : le gestionnaire attribue un véhicule à la demande.
 */
public record AccepterDemandeDto(

        @NotBlank
        String vehiculeId,

        @Size(max = 500)
        String commentaire
) {
}