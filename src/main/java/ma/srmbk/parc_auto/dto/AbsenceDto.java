package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.NotNull;

/**
 * « Je m'absente » / « Je suis de retour ».
 */
public record AbsenceDto(

        @NotNull
        Boolean absent
) {
}