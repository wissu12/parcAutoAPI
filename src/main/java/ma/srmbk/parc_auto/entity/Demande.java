package ma.srmbk.parc_auto.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ma.srmbk.parc_auto.entity.enums.StatutDemande;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demandes")
public class Demande {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "numeroSuivi", length = 40, unique = true, nullable = false)
    private String numeroSuivi;

    @Column(name = "agentId", columnDefinition = "char(36)", nullable = false)
    private String agentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "agentId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Utilisateur agent;

    @Column(name = "entiteId", columnDefinition = "char(36)", nullable = false)
    private String entiteId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "entiteId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Entite entite;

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

    @Column(name = "nombrePassagers", nullable = false)
    private Integer nombrePassagers = 1;

    @Column(name = "typeVehiculeSouhaite", length = 60)
    private String typeVehiculeSouhaite;

    @Column(name = "motif", length = 255, nullable = false)
    private String motif;

    @Column(name = "destination", length = 255, nullable = false)
    private String destination;

    @Column(name = "dateDepart", nullable = false)
    private LocalDateTime dateDepart;

    @Column(name = "dateRetourPrevue", nullable = false)
    private LocalDateTime dateRetourPrevue;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutDemande statut = StatutDemande.EN_ATTENTE_N1;

    @Column(name = "dateAnnulation")
    private LocalDateTime dateAnnulation;

    @OneToMany(mappedBy = "demande")
    @JsonIgnore
    private List<Validation> validations = new ArrayList<>();

    @OneToOne(mappedBy = "demande", fetch = FetchType.LAZY)
    private Attribution attribution;

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    public Demande() {
    }

    // Générer les getters et setters avec IntelliJ.

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNumeroSuivi() {
        return numeroSuivi;
    }

    public void setNumeroSuivi(String numeroSuivi) {
        this.numeroSuivi = numeroSuivi;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public Utilisateur getAgent() {
        return agent;
    }

    public void setAgent(Utilisateur agent) {
        this.agent = agent;
    }

    public String getEntiteId() {
        return entiteId;
    }

    public void setEntiteId(String entiteId) {
        this.entiteId = entiteId;
    }

    public Entite getEntite() {
        return entite;
    }

    public void setEntite(Entite entite) {
        this.entite = entite;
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
    }

    public Integer getNombrePassagers() {
        return nombrePassagers;
    }

    public void setNombrePassagers(Integer nombrePassagers) {
        this.nombrePassagers = nombrePassagers;
    }

    public String getTypeVehiculeSouhaite() {
        return typeVehiculeSouhaite;
    }

    public void setTypeVehiculeSouhaite(String typeVehiculeSouhaite) {
        this.typeVehiculeSouhaite = typeVehiculeSouhaite;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getDateDepart() {
        return dateDepart;
    }

    public void setDateDepart(LocalDateTime dateDepart) {
        this.dateDepart = dateDepart;
    }

    public LocalDateTime getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public void setDateRetourPrevue(LocalDateTime dateRetourPrevue) {
        this.dateRetourPrevue = dateRetourPrevue;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateAnnulation() {
        return dateAnnulation;
    }

    public void setDateAnnulation(LocalDateTime dateAnnulation) {
        this.dateAnnulation = dateAnnulation;
    }

    public List<Validation> getValidations() {
        return validations;
    }

    public void setValidations(List<Validation> validations) {
        this.validations = validations;
    }

    public Attribution getAttribution() {
        return attribution;
    }

    public void setAttribution(Attribution attribution) {
        this.attribution = attribution;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}