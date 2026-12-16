package ma.srmbk.parc_auto.dto;

import java.util.List;

/**
 * Indique au front si l'utilisateur est responsable d'entité
 * (pour afficher « Demandes à valider » et « Je m'absente »).
 */
public record ProfilValidationDto(
        boolean responsable,
        boolean absent,
        List<DemandeResponseDto.EntiteResumeDto> entites,
        long demandesAValider
) {
}