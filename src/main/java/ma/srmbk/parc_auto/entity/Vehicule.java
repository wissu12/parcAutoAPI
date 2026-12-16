package ma.srmbk.parc_auto.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ma.srmbk.parc_auto.entity.enums.CategorieVehicule;
import ma.srmbk.parc_auto.entity.enums.ModeAcquisition;
import ma.srmbk.parc_auto.entity.enums.StatutVehicule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicules")
public class Vehicule {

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

    @Column(name = "matricule", length = 20, unique = true, nullable = false)
    private String matricule;

    @Column(name = "kilometrage")
    private Integer kilometrage;

    @Column(name = "nombrePlaces")
    private Integer nombrePlaces;

    @Column(name = "marque", length = 80, nullable = false)
    private String marque;

    @Column(name = "genre", length = 60, nullable = false)
    private String genre;

    @Enumerated(EnumType.STRING)
    @Column(name = "categorie", nullable = false)
    private CategorieVehicule categorie = CategorieVehicule.VEHICULE;

    @Column(name = "carburant", length = 20)
    private String carburant = "Diesel";

    @Enumerated(EnumType.STRING)
    @Column(name = "modeAcquisition", nullable = false)
    private ModeAcquisition modeAcquisition;

    @Column(name = "dateMiseEnService")
    private LocalDate dateMiseEnService;

    @Column(name = "exMarcheLocation", length = 60)
    private String exMarcheLocation;

    @Column(name = "marcheLocation", length = 60)
    private String marcheLocation;

    @Column(name = "dateFinLocation")
    private LocalDate dateFinLocation;

    @Column(name = "carteCarburant", length = 30)
    private String carteCarburant;

    @Column(name = "gps", nullable = false)
    private Boolean gps = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutVehicule statut = StatutVehicule.EN_CIRCULATION;

    @Column(name = "utilisation", length = 190)
    private String utilisation;

    @Column(name = "origine", length = 30)
    private String origine;

    @OneToMany(mappedBy = "vehicule")
    @JsonIgnore
    private List<Attribution> attributions = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    public Vehicule() {
    }

    // Générer les getters et setters avec IntelliJ.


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
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public Integer getKilometrage() {
        return kilometrage;
    }

    public void setKilometrage(Integer kilometrage) {
        this.kilometrage = kilometrage;
    }

    public Integer getNombrePlaces() {
        return nombrePlaces;
    }

    public void setNombrePlaces(Integer nombrePlaces) {
        this.nombrePlaces = nombrePlaces;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public CategorieVehicule getCategorie() {
        return categorie;
    }

    public void setCategorie(CategorieVehicule categorie) {
        this.categorie = categorie;
    }

    public String getCarburant() {
        return carburant;
    }

    public void setCarburant(String carburant) {
        this.carburant = carburant;
    }

    public ModeAcquisition getModeAcquisition() {
        return modeAcquisition;
    }

    public void setModeAcquisition(ModeAcquisition modeAcquisition) {
        this.modeAcquisition = modeAcquisition;
    }

    public LocalDate getDateMiseEnService() {
        return dateMiseEnService;
    }

    public void setDateMiseEnService(LocalDate dateMiseEnService) {
        this.dateMiseEnService = dateMiseEnService;
    }

    public String getExMarcheLocation() {
        return exMarcheLocation;
    }

    public void setExMarcheLocation(String exMarcheLocation) {
        this.exMarcheLocation = exMarcheLocation;
    }

    public String getMarcheLocation() {
        return marcheLocation;
    }

    public void setMarcheLocation(String marcheLocation) {
        this.marcheLocation = marcheLocation;
    }

    public LocalDate getDateFinLocation() {
        return dateFinLocation;
    }

    public void setDateFinLocation(LocalDate dateFinLocation) {
        this.dateFinLocation = dateFinLocation;
    }

    public String getCarteCarburant() {
        return carteCarburant;
    }

    public void setCarteCarburant(String carteCarburant) {
        this.carteCarburant = carteCarburant;
    }

    public Boolean getGps() {
        return gps;
    }

    public void setGps(Boolean gps) {
        this.gps = gps;
    }

    public StatutVehicule getStatut() {
        return statut;
    }

    public void setStatut(StatutVehicule statut) {
        this.statut = statut;
    }

    public String getUtilisation() {
        return utilisation;
    }

    public void setUtilisation(String utilisation) {
        this.utilisation = utilisation;
    }

    public String getOrigine() {
        return origine;
    }

    public void setOrigine(String origine) {
        this.origine = origine;
    }

    public List<Attribution> getAttributions() {
        return attributions;
    }

    public void setAttributions(List<Attribution> attributions) {
        this.attributions = attributions;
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