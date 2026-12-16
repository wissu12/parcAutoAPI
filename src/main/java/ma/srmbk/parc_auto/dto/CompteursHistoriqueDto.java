package ma.srmbk.parc_auto.dto;

/**
 * Compteurs de l'historique des traitements (gestionnaire / admin).
 */
public record CompteursHistoriqueDto(
        long total,
        long acceptees,
        long refusees,
        long enMission,
        long cloturees
) {
}
