package ma.srmbk.parc_auto.dto;

import ma.srmbk.parc_auto.entity.enums.NiveauCarburant;
import ma.srmbk.parc_auto.entity.enums.StatutDemande;
import ma.srmbk.parc_auto.entity.enums.StatutVerification;
import ma.srmbk.parc_auto.entity.enums.TypeEtat;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Mission : demande acceptée, avec le véhicule attribué
 * et les états de départ et de retour (null tant qu'ils ne sont pas saisis).
 */
public record MissionDto(
        String id,
        String numeroSuivi,
        StatutDemande statut,
        String motif,
        String destination,
        LocalDateTime dateDepart,
        LocalDateTime dateRetourPrevue,
        Integer nombrePassagers,
        DemandeResponseDto.UtilisateurResumeDto agent,
        DemandeResponseDto.LocaliteResumeDto localite,
        VehiculeMissionDto vehicule,
        EtatDto depart,
        EtatDto retour
) {

    public record VehiculeMissionDto(
            String id,
            String matricule,
            String marque,
            String genre,
            Integer nombrePlaces,
            // Dernier kilométrage connu du véhicule
            Integer kilometrage
    ) {
    }

    public record EtatDto(
            String id,
            TypeEtat type,
            Integer kilometrage,
            NiveauCarburant niveauCarburant,
            String remarque,
            StatutVerification statutVerification,
            LocalDateTime dateSaisie,
            DemandeResponseDto.UtilisateurResumeDto saisiPar,
            LocalDateTime dateVerification,
            String commentaireVerification,
            DemandeResponseDto.UtilisateurResumeDto verifiePar,
            Boolean miseEnMaintenance,
            List<DommageDto> dommages,
            List<PhotoDto> photos
    ) {
    }

    public record DommageDto(
            String id,
            String zone,
            String description,
            boolean ajouteParGestionnaire,
            String note,
            LocalDateTime createdAt
    ) {
    }

    // L'image se télécharge sur GET /api/missions/photos/{id}
    public record PhotoDto(
            String id,
            LocalDateTime createdAt
    ) {
    }
}
