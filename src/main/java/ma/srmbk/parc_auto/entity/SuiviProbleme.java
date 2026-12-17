package ma.srmbk.parc_auto.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

/** Étape de suivi d'un problème signalé à la récupération d'un véhicule. */
@Entity
@Table(name = "suivis_probleme")
public class SuiviProbleme {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "demandeId", columnDefinition = "char(36)", nullable = false)
    private String demandeId;

    @Column(name = "auteurId", columnDefinition = "char(36)", nullable = false)
    private String auteurId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteurId", referencedColumnName = "id", insertable = false, updatable = false)
    private Utilisateur auteur;

    @Column(name = "type", length = 20, nullable = false)
    private String type;

    @Column(name = "commentaire", length = 500, nullable = false)
    private String commentaire;

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    public SuiviProbleme() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDemandeId() { return demandeId; }
    public void setDemandeId(String demandeId) { this.demandeId = demandeId; }

    public String getAuteurId() { return auteurId; }
    public void setAuteurId(String auteurId) { this.auteurId = auteurId; }

    public Utilisateur getAuteur() { return auteur; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
