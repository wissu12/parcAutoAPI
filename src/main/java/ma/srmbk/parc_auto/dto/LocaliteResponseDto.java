
package ma.srmbk.parc_auto.dto;

import java.time.LocalDateTime;

public record LocaliteResponseDto(
        String id,
        String code,
        String nom,
        Boolean actif,
        String gestionnaireId,
        GestionnaireResponseDto gestionnaire,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
