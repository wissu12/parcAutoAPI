package ma.srmbk.parc_auto.dto;

/**
 * Entité proposée dans le formulaire d'inscription publique.
 * Volontairement réduite : aucune information sensible n'est exposée.
 */
public record EntiteInscriptionDto(
        String id,
        String nom,
        String type
) {
}
