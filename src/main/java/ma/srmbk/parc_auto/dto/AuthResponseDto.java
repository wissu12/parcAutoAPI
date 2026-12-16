
package ma.srmbk.parc_auto.dto;

public record AuthResponseDto(

        String token,
        String tokenType,
        long expiresIn,

        String id,
        String matricule,
        String nom,
        String prenom,
        String email,
        String role,

        Boolean mustChangePassword

) {
}
