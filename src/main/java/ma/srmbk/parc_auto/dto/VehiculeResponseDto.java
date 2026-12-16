
package ma.srmbk.parc_auto.dto;

import ma.srmbk.parc_auto.entity.enums.CategorieVehicule;
import ma.srmbk.parc_auto.entity.enums.ModeAcquisition;
import ma.srmbk.parc_auto.entity.enums.StatutVehicule;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record VehiculeResponseDto(
        String id,
        String matricule,
        String marque,
        String genre,
        CategorieVehicule categorie,
        String carburant,
        ModeAcquisition modeAcquisition,
        LocalDate dateMiseEnService,
        String exMarcheLocation,
        String marcheLocation,
        LocalDate dateFinLocation,
        String carteCarburant,
        Boolean gps,
        StatutVehicule statut,
        String utilisation,
        String origine,
        Integer kilometrage,
        Integer nombrePlaces,
        LocaliteResumeDto localite,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record LocaliteResumeDto(
            String id,
            String code,
            String nom
    ) {
    }
}
