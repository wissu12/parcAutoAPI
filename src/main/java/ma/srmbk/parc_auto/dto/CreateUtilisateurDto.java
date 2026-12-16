
package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.srmbk.parc_auto.entity.enums.Role;

public class CreateUtilisateurDto {

    @NotBlank(message = "Le matricule est obligatoire.")
    @Size(max = 32)
    private String matricule;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 50)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 50)
    private String prenom;

    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "Adresse email invalide.")
    @Size(max = 190)
    private String email;

    @NotNull(message = "Le rôle est obligatoire.")
    private Role role;

    @NotBlank(message = "Le mot de passe temporaire est obligatoire.")
    @Size(min = 8, max = 72)
    private String passwordTemporaire;

    @NotBlank(message = "L'entité d'affectation est obligatoire.")
    private String entiteId;

    // Le compte est inactif par défaut.
    private Boolean actif = false;

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getPasswordTemporaire() {
        return passwordTemporaire;
    }

    public void setPasswordTemporaire(String passwordTemporaire) {
        this.passwordTemporaire = passwordTemporaire;
    }

    public String getEntiteId() {
        return entiteId;
    }

    public void setEntiteId(String entiteId) {
        this.entiteId = entiteId;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}
