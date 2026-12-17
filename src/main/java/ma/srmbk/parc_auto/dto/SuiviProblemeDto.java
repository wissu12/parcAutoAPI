package ma.srmbk.parc_auto.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Une étape de l'historique d'un problème signalé :
 * SIGNALE (agent), NOTIFIE (parc prévenu), NOTE (suivi du gestionnaire), RESOLU.
 */
public record SuiviProblemeDto(
        String type,
        LocalDateTime date,
        DemandeResponseDto.UtilisateurResumeDto auteur,
        String commentaire,
        // SIGNALE : les problèmes ; NOTIFIE : les personnes prévenues
        List<String> details
) {
}
