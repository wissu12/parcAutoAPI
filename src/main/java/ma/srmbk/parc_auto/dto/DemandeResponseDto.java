package ma.srmbk.parc_auto.dto;

import ma.srmbk.parc_auto.entity.enums.DecisionValidation;
import ma.srmbk.parc_auto.entity.enums.EtapeValidation;
import ma.srmbk.parc_auto.entity.enums.StatutDemande;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Demande de véhicule.
 * Dans les listes, « validations » est null ; il est rempli dans le détail.
 */
public record DemandeResponseDto(
        String id,
        String numeroSuivi,
        StatutDemande statut,
        String motif,
        String destination,
        LocalDateTime dateDepart,
        LocalDateTime dateRetourPrevue,
        Integer nombrePassagers,
        String typeVehiculeSouhaite,
        UtilisateurResumeDto agent,
        EntiteResumeDto entite,
        LocaliteResumeDto localite,
        // Validateur actuellement attendu (responsable ou gestionnaire), sinon null
        UtilisateurResumeDto validateurEnAttente,
        // Vrai si la demande a été redirigée (responsable absent)
        boolean redirigee,
        // Motif du refus, si la demande est refusée
        String motifRefus,
        boolean annulable,
        AttributionResumeDto attribution,
        // Problème signalé par l'agent à la récupération : EN_ATTENTE, RESOLU, sinon null
        String problemeSignale,
        List<ValidationDto> validations,
        LocalDateTime dateAnnulation,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public record UtilisateurResumeDto(
            String id,
            String matricule,
            String nom,
            String prenom
    ) {
    }

    public record EntiteResumeDto(
            String id,
            String nom
    ) {
    }

    public record LocaliteResumeDto(
            String id,
            String code,
            String nom
    ) {
    }

    public record ValidationDto(
            String id,
            EtapeValidation etape,
            Integer ordre,
            UtilisateurResumeDto validateur,
            DecisionValidation decision,
            String commentaire,
            LocalDateTime dateDecision,
            boolean redirigee
    ) {
    }

    public record AttributionResumeDto(
            String id,
            String vehiculeId,
            String vehiculeMatricule,
            String vehiculeMarque,
            String vehiculeGenre,
            UtilisateurResumeDto gestionnaire,
            LocalDateTime dateAttribution,
            LocalDateTime dateCloture
    ) {
    }
}