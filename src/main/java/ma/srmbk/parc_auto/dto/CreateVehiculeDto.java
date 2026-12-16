
package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.*;
import ma.srmbk.parc_auto.entity.enums.CategorieVehicule;
import ma.srmbk.parc_auto.entity.enums.ModeAcquisition;
import ma.srmbk.parc_auto.entity.enums.StatutVehicule;

import java.time.LocalDate;

public class CreateVehiculeDto {

    @NotBlank
    @Size(min = 2, max = 20)
    private String matricule;

    @NotBlank
    @Size(max = 80)
    private String marque;

    @NotBlank
    @Size(max = 60)
    private String genre;

    @NotNull
    private ModeAcquisition modeAcquisition;

    private CategorieVehicule categorie;

    @Pattern(regexp = "Diesel|Essence|Electrique|Hybride")
    private String carburant;

    private StatutVehicule statut;

    @Min(0)
    @Max(9999999)
    private Integer kilometrage;

    @Min(1)
    @Max(99)
    private Integer nombrePlaces;

    private LocalDate dateMiseEnService;

    @Size(max = 60)
    private String exMarcheLocation;

    @Size(max = 60)
    private String marcheLocation;

    private LocalDate dateFinLocation;

    @Size(max = 30)
    private String carteCarburant;

    @Size(max = 190)
    private String utilisation;

    @Size(max = 30)
    private String origine;

    private Boolean gps;

    private String localiteId;

    // Getters et Setters

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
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

    public ModeAcquisition getModeAcquisition() {
        return modeAcquisition;
    }

    public void setModeAcquisition(ModeAcquisition modeAcquisition) {
        this.modeAcquisition = modeAcquisition;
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

    public StatutVehicule getStatut() {
        return statut;
    }

    public void setStatut(StatutVehicule statut) {
        this.statut = statut;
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

    public Boolean getGps() {
        return gps;
    }

    public void setGps(Boolean gps) {
        this.gps = gps;
    }

    public String getLocaliteId() {
        return localiteId;
    }

    public void setLocaliteId(String localiteId) {
        this.localiteId = localiteId;
    }
}
