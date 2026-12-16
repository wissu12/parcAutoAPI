package ma.srmbk.parc_auto.dto;

/**
 * Compteurs de l'écran d'accueil de l'agent.
 */
public record CompteursDemandesDto(
        long missionsAFaire,
        long demandesEnCours,
        long demandesValidees,
        long demandesRefusees
) {
}