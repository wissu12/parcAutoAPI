package ma.srmbk.parc_auto.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ma.srmbk.parc_auto.entity.enums.DecisionValidation;
import ma.srmbk.parc_auto.entity.enums.EtapeValidation;

import java.time.LocalDateTime;

@Entity
@Table(name = "validations")
public class Validation {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "demandeId", columnDefinition = "char(36)", nullable = false)
    private String demandeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "demandeId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    @JsonIgnore
    private Demande demande;

    @Enumerated(EnumType.STRING)
    @Column(name = "etape", nullable = false)
    private EtapeValidation etape;

    @Column(name = "ordre", nullable = false)
    private Integer ordre;

    @Column(name = "validateurId", columnDefinition = "char(36)", nullable = false)
    private String validateurId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "validateurId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private Utilisateur validateur;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false)
    private DecisionValidation decision = DecisionValidation.EN_ATTENTE;

    @Column(name = "commentaire", length = 500)
    private String commentaire;

    @Column(name = "dateDecision")
    private LocalDateTime dateDecision;

    @Column(name = "redirigee", nullable = false)
    private Boolean redirigee = false;

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    public Validation() {
    }

    // Générer les getters et setters avec IntelliJ.

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public EtapeValidation getEtape() {
        return etape;
    }

    public void setEtape(EtapeValidation etape) {
        this.etape = etape;
    }

    public Integer getOrdre() {
        return ordre;
    }

    public void setOrdre(Integer ordre) {
        this.ordre = ordre;
    }

    public String getValidateurId() {
        return validateurId;
    }

    public void setValidateurId(String validateurId) {
        this.validateurId = validateurId;
    }

    public Utilisateur getValidateur() {
        return validateur;
    }

    public void setValidateur(Utilisateur validateur) {
        this.validateur = validateur;
    }

    public DecisionValidation getDecision() {
        return decision;
    }

    public void setDecision(DecisionValidation decision) {
        this.decision = decision;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getDateDecision() {
        return dateDecision;
    }

    public void setDateDecision(LocalDateTime dateDecision) {
        this.dateDecision = dateDecision;
    }

    public Boolean getRedirigee() {
        return redirigee;
    }

    public void setRedirigee(Boolean redirigee) {
        this.redirigee = redirigee;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}