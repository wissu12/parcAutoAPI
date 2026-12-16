
package ma.srmbk.parc_auto.dto;

import ma.srmbk.parc_auto.entity.enums.Role;
import ma.srmbk.parc_auto.entity.enums.TypeEntite;

import java.time.LocalDateTime;
import java.util.List;

public record EntiteResponseDto(

        String id,

        String localiteId,
        LocaliteResumeDto localite,

        TypeEntite type,

        String parentId,
        EntiteResumeDto parent,

        List<EntiteResumeDto> enfants,

        String nom,
        Boolean actif,

        String responsableId,
        UtilisateurResumeDto responsable,

        List<UtilisateurResumeDto> utilisateurs,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {

    public record LocaliteResumeDto(
            String id,
            String code,
            String nom
    ) {}

    public record EntiteResumeDto(
            String id,
            String nom,
            TypeEntite type,
            Boolean actif
    ) {}

    public record UtilisateurResumeDto(
            String id,
            String matricule,
            String nom,
            String prenom,
            String email,
            Role role
    ) {}
}
