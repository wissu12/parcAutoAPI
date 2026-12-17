package ma.srmbk.parc_auto.dto;

import ma.srmbk.parc_auto.entity.enums.NiveauCarburant;
import ma.srmbk.parc_auto.entity.enums.TypeEtat;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Fiche véhicule : état actuel, dommages connus et historique des missions.
 */
public record VehiculeFicheDto(
        String vehiculeId,
        EtatActuelDto etatActuel,
        MissionDto missionEnCours,
        List<DommageVehiculeDto> dommages,
        List<MissionDto> missions
) {

    // Dernier relevé connu (départ ou retour)
    public record EtatActuelDto(
            Integer kilometrage,
            NiveauCarburant niveauCarburant,
            TypeEtat type,
            LocalDateTime dateSaisie,
            String numeroSuivi
    ) {
    }

    public record DommageVehiculeDto(
            String id,
            String zone,
            String description,
            boolean ajouteParGestionnaire,
            String note,
            LocalDateTime createdAt,
            String demandeId,
            String numeroSuivi
    ) {
    }
}
