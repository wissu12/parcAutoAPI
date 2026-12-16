
package ma.srmbk.parc_auto.dto;

import ma.srmbk.parc_auto.entity.enums.Role;

import java.time.LocalDateTime;

public record UtilisateurResponseDto(

        String id,

        String matricule,

        String nom,

        String prenom,

        String email,

        Role role,

        Boolean actif,

        Boolean mustChangePassword,

        Boolean absent,

        String entiteId,

        EntiteResumeDto entite,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {

    public record EntiteResumeDto(
            String id,
            String nom,
            String type
    ) {}
}
