package ma.srmbk.parc_auto.dto;

import ma.srmbk.parc_auto.entity.enums.CategorieVehicule;
import ma.srmbk.parc_auto.entity.enums.NiveauCarburant;
import ma.srmbk.parc_auto.entity.enums.StatutDemande;
import ma.srmbk.parc_auto.entity.enums.StatutVerification;
import ma.srmbk.parc_auto.entity.enums.TypeEtat;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Un contrôle d'état du véhicule (relevé de départ ou de retour),
 * pour le module « État des véhicules » : historique, analyse et export.
 */
public record ControleEtatDto(
        String id,
        TypeEtat type,
        LocalDateTime dateSaisie,
        Integer kilometrage,
        // Retour seulement : kilomètres parcourus pendant la mission
        Integer kmParcourus,
        NiveauCarburant niveauCarburant,
        String remarque,
        StatutVerification statutVerification,
        LocalDateTime dateVerification,
        String commentaireVerification,
        DemandeResponseDto.UtilisateurResumeDto verifiePar,
        Boolean miseEnMaintenance,
        DemandeResponseDto.UtilisateurResumeDto agent,
        DemandeControleDto demande,
        VehiculeControleDto vehicule,
        DemandeResponseDto.LocaliteResumeDto localite,
        List<MissionDto.DommageDto> dommages,
        int nombrePhotos,
        // Entité de l'agent (structure qui a fait la demande)
        DemandeResponseDto.EntiteResumeDto entite,
        // Gestionnaire du parc qui a attribué le véhicule
        DemandeResponseDto.UtilisateurResumeDto gestionnaire
) {

    public record DemandeControleDto(
            String id,
            String numeroSuivi,
            StatutDemande statut,
            String destination,
            String motif
    ) {
    }

    public record VehiculeControleDto(
            String id,
            String matricule,
            String marque,
            String genre,
            CategorieVehicule categorie
    ) {
    }
}
