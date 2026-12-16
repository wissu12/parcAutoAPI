package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.*;

public class CreateLocaliteDto {

    @NotBlank
    @Size(min = 2, max = 20)
    @Pattern(regexp = "^[A-Z0-9_-]+$")
    private String code;

    @NotBlank
    @Size(min = 2, max = 120)
    private String nom;

    private String gestionnaireId;

    private Boolean actif;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getGestionnaireId() {
        return gestionnaireId;
    }

    public void setGestionnaireId(String gestionnaireId) {
        this.gestionnaireId = gestionnaireId;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}