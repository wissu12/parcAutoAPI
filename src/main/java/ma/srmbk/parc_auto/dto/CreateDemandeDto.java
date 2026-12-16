package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Formulaire « Demander un véhicule ».
 * Le nombre de passagers inclut le demandeur ; le type souhaité est indicatif.
 */
public record CreateDemandeDto(

        @NotBlank
        @Size(max = 255)
        String motif,

        @NotBlank
        @Size(max = 255)
        String destination,

        @NotNull
        LocalDateTime dateDepart,

        @NotNull
        LocalDateTime dateRetourPrevue,

        @Min(1)
        @Max(99)
        Integer nombrePassagers,

        @Size(max = 60)
        String typeVehiculeSouhaite
) {
}