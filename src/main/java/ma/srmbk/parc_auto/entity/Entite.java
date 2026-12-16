
package ma.srmbk.parc_auto.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import ma.srmbk.parc_auto.entity.enums.TypeEntite;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;



import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "entites")
public class Entite {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "localiteId", columnDefinition = "char(36)", nullable = false)
    private String localiteId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "localiteId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Localite localite;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private TypeEntite type;

    @Column(name = "parentId", columnDefinition = "char(36)")
    private String parentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "parentId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Entite parent;

    @OneToMany(mappedBy = "parent")
    @JsonIgnore
    private List<Entite> enfants = new ArrayList<>();

    @Column(name = "nom", length = 190, nullable = false)
    private String nom;

    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    @Column(name = "responsableId", columnDefinition = "char(36)")
    private String responsableId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "responsableId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Utilisateur responsable;

    @OneToMany(mappedBy = "entite")
    @JsonIgnore
    private List<Utilisateur> utilisateurs = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    public Entite() {
    }

    // Getters et Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLocaliteId() {
        return localiteId;
    }

    public void setLocaliteId(String localiteId) {
        this.localiteId = localiteId;
    }

    public Localite getLocalite() {
        return localite;
    }

    public void setLocalite(Localite localite) {
        this.localite = localite;
        this.localiteId = localite != null ? localite.getId() : null;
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

    public Entite getParent() {
        return parent;
    }

    public void setParent(Entite parent) {
        this.parent = parent;
        this.parentId = parent != null ? parent.getId() : null;
    }

    public List<Entite> getEnfants() {
        return enfants;
    }

    public void setEnfants(List<Entite> enfants) {
        this.enfants = enfants;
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

    public Utilisateur getResponsable() {
        return responsable;
    }

    public void setResponsable(Utilisateur responsable) {
        this.responsable = responsable;
        this.responsableId = responsable != null
                ? responsable.getId()
                : null;
    }

    public List<Utilisateur> getUtilisateurs() {
        return utilisateurs;
    }

    public void setUtilisateurs(List<Utilisateur> utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
