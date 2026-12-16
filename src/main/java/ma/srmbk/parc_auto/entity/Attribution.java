package ma.srmbk.parc_auto.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "attributions")
public class Attribution {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "demandeId", columnDefinition = "char(36)", unique = true, nullable = false)
    private String demandeId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "demandeId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    @JsonIgnore
    private Demande demande;

    @Column(name = "vehiculeId", columnDefinition = "char(36)", nullable = false)
    private String vehiculeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "vehiculeId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Vehicule vehicule;

    @Column(name = "gestionnaireId", columnDefinition = "char(36)", nullable = false)
    private String gestionnaireId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "gestionnaireId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Utilisateur gestionnaire;

    @CreationTimestamp
    @Column(name = "dateAttribution", updatable = false)
    private LocalDateTime dateAttribution;

    @Column(name = "dateCloture")
    private LocalDateTime dateCloture;

    @OneToMany(mappedBy = "attribution")
    @JsonIgnore
    private List<EtatVehicule> etats = new ArrayList<>();

    public Attribution() {
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
    // Générer les getters et setters avec IntelliJ.

    public String getDemandeId() {
        return demandeId;
    }

    public void setDemandeId(String demandeId) {
        this.demandeId = demandeId;
    }

    public Demande getDemande() {
        return demande;
    }

    public void setDemande(Demande demande) {
        this.demande = demande;
    }

    public String getVehiculeId() {
        return vehiculeId;
    }

    public void setVehiculeId(String vehiculeId) {
        this.vehiculeId = vehiculeId;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public void setVehicule(Vehicule vehicule) {
        this.vehicule = vehicule;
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
    }

    public LocalDateTime getDateAttribution() {
        return dateAttribution;
    }

    public void setDateAttribution(LocalDateTime dateAttribution) {
        this.dateAttribution = dateAttribution;
    }

    public LocalDateTime getDateCloture() {
        return dateCloture;
    }

    public void setDateCloture(LocalDateTime dateCloture) {
        this.dateCloture = dateCloture;
    }

    public List<EtatVehicule> getEtats() {
        return etats;
    }

    public void setEtats(List<EtatVehicule> etats) {
        this.etats = etats;
    }
}