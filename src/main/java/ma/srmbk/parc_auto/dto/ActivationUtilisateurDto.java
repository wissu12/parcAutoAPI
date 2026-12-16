
package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.NotNull;

public class ActivationUtilisateurDto {

    @NotNull(message = "L'état d'activation est obligatoire.")
    private Boolean actif;

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}
