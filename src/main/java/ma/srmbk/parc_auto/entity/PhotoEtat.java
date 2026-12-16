
package ma.srmbk.parc_auto.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "photos_etat")
public class PhotoEtat {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "char(36)", nullable = false)
    private String id;

    @Column(
            name = "etatVehiculeId",
            columnDefinition = "char(36)",
            nullable = false
    )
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

    @Column(name = "chemin", length = 255, nullable = false)
    private String chemin;

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    public PhotoEtat() {
    }

    // Getters et Setters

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
        this.etatVehiculeId = etatVehicule != null
                ? etatVehicule.getId()
                : null;
    }

    public String getChemin() {
        return chemin;
    }

    public void setChemin(String chemin) {
        this.chemin = chemin;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
