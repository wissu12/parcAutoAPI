
package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginDto(

        @NotBlank(message = "Le matricule est obligatoire.")
        String matricule,

        @NotBlank(message = "Le mot de passe est obligatoire.")
        String password

) {
}
