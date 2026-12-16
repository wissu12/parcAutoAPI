
package ma.srmbk.parc_auto.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "localites")
public class Localite {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "code", length = 20, unique = true, nullable = false)
    private String code;

    @Column(name = "nom", length = 120, unique = true, nullable = false)
    private String nom;

    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    @Column(name = "gestionnaireId", columnDefinition = "char(36)")
    private String gestionnaireId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "gestionnaireId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Utilisateur gestionnaire;

    @OneToMany(mappedBy = "localite")
    @JsonIgnore
    private List<Entite> entites = new ArrayList<>();

    @OneToMany(mappedBy = "localite")
    @JsonIgnore
    private List<Vehicule> vehicules = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    public Localite() {
    }

    // Getters et Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    public String getGestionnaireId() {
        return gestionnaireId;
    }

    public void setGestionnaireId(String gestionnaireId) {
        this.gestionnaireId = gestionnaireId;
    }

    public Utilisateur getGestionnaire() {
        return gestionnaire;
    }

    public void setGestionnaire(Utilisateur gestionnaire) {
        this.gestionnaire = gestionnaire;
        this.gestionnaireId = gestionnaire != null
                ? gestionnaire.getId()
                : null;
    }

    public List<Entite> getEntites() {
        return entites;
    }

    public void setEntites(List<Entite> entites) {
        this.entites = entites;
    }

    public List<Vehicule> getVehicules() {
        return vehicules;
    }

    public void setVehicules(List<Vehicule> vehicules) {
        this.vehicules = vehicules;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }


}
