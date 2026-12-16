
package ma.srmbk.parc_auto.dto;

public record GestionnaireResponseDto(
        String id,
        String matricule,
        String nom,
        String prenom,
        String email
) {
}
