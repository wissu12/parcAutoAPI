
package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ma.srmbk.parc_auto.entity.enums.TypeEntite;

public class CreateEntiteDto {

    @NotBlank(message = "La localité est obligatoire.")
    @Pattern(
            regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$",
            message = "Identifiant de localité invalide."
    )
    private String localiteId;

    @NotNull(message = "Le type d'entité est obligatoire.")
    private TypeEntite type;

    @Pattern(
            regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$",
            message = "Identifiant du parent invalide."
    )
    private String parentId;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(min = 2, max = 190, message = "Le nom doit contenir entre 2 et 190 caractères.")
    private String nom;

    private Boolean actif = true;

    @Pattern(
            regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$",
            message = "Identifiant du responsable invalide."
    )
    private String responsableId;

    public CreateEntiteDto() {
    }

    public String getLocaliteId() {
        return localiteId;
    }

    public void setLocaliteId(String localiteId) {
        this.localiteId = localiteId;
    }

    public TypeEntite getType() {
        return type;
    }

    public void setType(TypeEntite type) {
        this.type = type;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    public String getResponsableId() {
        return responsableId;
    }

    public void setResponsableId(String responsableId) {
        this.responsableId = responsableId;
    }
}
