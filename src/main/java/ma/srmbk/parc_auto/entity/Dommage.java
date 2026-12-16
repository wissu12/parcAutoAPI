package ma.srmbk.parc_auto.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;

@Entity
@Table(name = "dommages")
public class Dommage {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "etatVehiculeId", columnDefinition = "char(36)", nullable = false)
    private String etatVehiculeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "etatVehiculeId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    @JsonIgnore
    private EtatVehicule etatVehicule;

    @Column(name = "zone", length = 60, nullable = false)
    private String zone;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "ajouteParId", columnDefinition = "char(36)", nullable = false)
    private String ajouteParId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "ajouteParId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Utilisateur ajoutePar;

    @Column(name = "ajouteParGestionnaire", nullable = false)
    private Boolean ajouteParGestionnaire = false;

    @Column(name = "note", length = 500)
    private String note;

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    public Dommage() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEtatVehiculeId() {
        return etatVehiculeId;
    }

    public void setEtatVehiculeId(String etatVehiculeId) {
        this.etatVehiculeId = etatVehiculeId;
    }

    public EtatVehicule getEtatVehicule() {
        return etatVehicule;
    }

    public void setEtatVehicule(EtatVehicule etatVehicule) {
        this.etatVehicule = etatVehicule;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAjouteParId() {
        return ajouteParId;
    }

    public void setAjouteParId(String ajouteParId) {
        this.ajouteParId = ajouteParId;
    }

    public Utilisateur getAjoutePar() {
        return ajoutePar;
    }

    public void setAjoutePar(Utilisateur ajoutePar) {
        this.ajoutePar = ajoutePar;
    }

    public Boolean getAjouteParGestionnaire() {
        return ajouteParGestionnaire;
    }

    public void setAjouteParGestionnaire(Boolean ajouteParGestionnaire) {
        this.ajouteParGestionnaire = ajouteParGestionnaire;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}