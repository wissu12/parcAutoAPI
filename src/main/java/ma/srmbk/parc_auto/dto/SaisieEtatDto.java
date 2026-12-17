package ma.srmbk.parc_auto.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.srmbk.parc_auto.entity.enums.NiveauCarburant;

import java.util.List;

/**
 * Saisie de l'état du véhicule (départ ou retour).
 * Les dommages ne sont pris en compte qu'au retour.
 */
public record SaisieEtatDto(

        @NotNull(message = "Le kilométrage est obligatoire.")
        @Min(value = 0, message = "Le kilométrage doit être positif.")
        @Max(value = 2_000_000, message = "Le kilométrage semble incorrect.")
        Integer kilometrage,

        @NotNull(message = "Le niveau de carburant est obligatoire.")
        NiveauCarburant niveauCarburant,

        @Size(max = 500, message = "La remarque ne doit pas dépasser 500 caractères.")
        String remarque,

        @Size(max = 30, message = "Trop de dommages déclarés.")
        @Valid List<DommageSaisi> dommages
) {

    public record DommageSaisi(

            @NotBlank(message = "La zone du dommage est obligatoire.")
            @Size(max = 60)
            String zone,

            @NotBlank(message = "Décrivez chaque dommage en une phrase.")
            @Size(max = 500, message = "La description d'un dommage ne doit pas dépasser 500 caractères.")
            String description
    ) {
    }
}
