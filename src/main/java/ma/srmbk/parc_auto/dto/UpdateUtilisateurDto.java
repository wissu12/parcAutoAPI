
package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import ma.srmbk.parc_auto.entity.enums.Role;

public class UpdateUtilisateurDto {

    @Size(max = 32, message = "Le matricule ne doit pas dépasser 32 caractères.")
    private String matricule;

    @Size(max = 50, message = "Le nom ne doit pas dépasser 50 caractères.")
    private String nom;

    @Size(max = 50, message = "Le prénom ne doit pas dépasser 50 caractères.")
    private String prenom;

    @Email(message = "Adresse email invalide.")
    @Size(max = 190)
    private String email;

    private Role role;

    private Boolean actif;

    private Boolean absent;

    private String entiteId;

    // Permet de distinguer :
    // - entiteId absent : ne pas modifier l'entité
    // - entiteId = null : supprimer le rattachement
    // - entiteId renseigné : affecter une nouvelle entité
    private boolean entiteIdPresent = false;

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

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    public Boolean getAbsent() {
        return absent;
    }

    public void setAbsent(Boolean absent) {
        this.absent = absent;
    }

    public String getEntiteId() {
        return entiteId;
    }

    public void setEntiteId(String entiteId) {
        this.entiteId = entiteId;
        this.entiteIdPresent = true;
    }

    public boolean isEntiteIdPresent() {
        return entiteIdPresent;
    }
}
