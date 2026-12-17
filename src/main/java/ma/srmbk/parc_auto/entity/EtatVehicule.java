
package ma.srmbk.parc_auto.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ma.srmbk.parc_auto.entity.enums.NiveauCarburant;
import ma.srmbk.parc_auto.entity.enums.StatutVerification;
import ma.srmbk.parc_auto.entity.enums.TypeEtat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "etats_vehicule")
public class EtatVehicule {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "char(36)", nullable = false)
    private String id;

    @Column(name = "attributionId", columnDefinition = "char(36)", nullable = false)
    private String attributionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "attributionId",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    @JsonIgnore
    private Attribution attribution;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private TypeEtat type;

    @Column(name = "kilometrage", nullable = false)
    private Integer kilometrage;

    @Enumerated(EnumType.STRING)
    @Column(name = "niveauCarburant", nullable = false)
    private NiveauCarburant niveauCarburant;

    @Column(name = "remarque", length = 500)
    private String remarque;

    @Enumerated(EnumType.STRING)
    @Column(name = "statutVerification", nullable = false)
    private StatutVerification statutVerification =
            StatutVerification.EN_ATTENTE;

    @Column(name = "verifiePar", columnDefinition = "char(36)")
    private String verifiePar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "verifiePar",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    @JsonIgnore
    private Utilisateur verificateur;

    @Column(name = "dateVerification")
    private LocalDateTime dateVerification;

    // Commentaire du gestionnaire lors du contrôle du retour (obligatoire si anomalie)
    @Column(name = "commentaireVerification", length = 500)
    private String commentaireVerification;

    // Retour vérifié : le gestionnaire a mis le véhicule en maintenance
    @Column(name = "miseEnMaintenance")
    private Boolean miseEnMaintenance;

    @Column(name = "saisiPar", columnDefinition = "char(36)", nullable = false)
    private String saisiPar;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "saisiPar",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    @JsonIgnore
    private Utilisateur auteur;

    @CreationTimestamp
    @Column(name = "dateSaisie", updatable = false)
    private LocalDateTime dateSaisie;

    @OneToMany(mappedBy = "etatVehicule")
    @JsonIgnore
    private List<Dommage> dommages = new ArrayList<>();

    @OneToMany(mappedBy = "etatVehicule")
    @JsonIgnore
    private List<PhotoEtat> photos = new ArrayList<>();

    public EtatVehicule() {
    }

    // Getters et Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAttributionId() {
        return attributionId;
    }

    public void setAttributionId(String attributionId) {
        this.attributionId = attributionId;
    }

    public Attribution getAttribution() {
        return attribution;
    }

    public void setAttribution(Attribution attribution) {
        this.attribution = attribution;
        this.attributionId = attribution != null ? attribution.getId() : null;
    }

    public TypeEtat getType() {
        return type;
    }

    public void setType(TypeEtat type) {
        this.type = type;
    }

    public Integer getKilometrage() {
        return kilometrage;
    }

    public void setKilometrage(Integer kilometrage) {
        this.kilometrage = kilometrage;
    }

    public NiveauCarburant getNiveauCarburant() {
        return niveauCarburant;
    }

    public void setNiveauCarburant(NiveauCarburant niveauCarburant) {
        this.niveauCarburant = niveauCarburant;
    }

    public String getRemarque() {
        return remarque;
    }

    public void setRemarque(String remarque) {
        this.remarque = remarque;
    }

    public StatutVerification getStatutVerification() {
        return statutVerification;
    }

    public void setStatutVerification(StatutVerification statutVerification) {
        this.statutVerification = statutVerification;
    }

    public String getVerifiePar() {
        return verifiePar;
    }

    public void setVerifiePar(String verifiePar) {
        this.verifiePar = verifiePar;
    }

    public Utilisateur getVerificateur() {
        return verificateur;
    }

    public LocalDateTime getDateVerification() {
        return dateVerification;
    }

    public void setDateVerification(LocalDateTime dateVerification) {
        this.dateVerification = dateVerification;
    }

    public String getSaisiPar() {
        return saisiPar;
    }

    public void setSaisiPar(String saisiPar) {
        this.saisiPar = saisiPar;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public LocalDateTime getDateSaisie() {
        return dateSaisie;
    }

    public List<Dommage> getDommages() {
        return dommages;
    }

    public void setDommages(List<Dommage> dommages) {
        this.dommages = dommages;
    }

    public List<PhotoEtat> getPhotos() {
        return photos;
    }

    public void setPhotos(List<PhotoEtat> photos) {
        this.photos = photos;
    }

    public String getCommentaireVerification() {
        return commentaireVerification;
    }

    public void setCommentaireVerification(String commentaireVerification) {
        this.commentaireVerification = commentaireVerification;
    }

    public Boolean getMiseEnMaintenance() {
        return miseEnMaintenance;
    }

    public void setMiseEnMaintenance(Boolean miseEnMaintenance) {
        this.miseEnMaintenance = miseEnMaintenance;
    }
}
