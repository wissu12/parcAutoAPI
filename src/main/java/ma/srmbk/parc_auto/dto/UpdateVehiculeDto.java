
package ma.srmbk.parc_auto.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.*;
import ma.srmbk.parc_auto.entity.enums.CategorieVehicule;
import ma.srmbk.parc_auto.entity.enums.ModeAcquisition;
import ma.srmbk.parc_auto.entity.enums.StatutVehicule;

import java.time.LocalDate;

public class UpdateVehiculeDto {

    private String matricule;
    private String marque;
    private String genre;
    private ModeAcquisition modeAcquisition;
    private CategorieVehicule categorie;
    private String carburant;
    private StatutVehicule statut;
    private Integer kilometrage;
    private Integer nombrePlaces;
    private LocalDate dateMiseEnService;
    private String exMarcheLocation;
    private String marcheLocation;
    private LocalDate dateFinLocation;
    private String carteCarburant;
    private String utilisation;
    private String origine;
    private Boolean gps;
    private String localiteId;

    private boolean matriculePresent;
    private boolean marquePresent;
    private boolean genrePresent;
    private boolean modeAcquisitionPresent;
    private boolean categoriePresent;
    private boolean carburantPresent;
    private boolean statutPresent;
    private boolean kilometragePresent;
    private boolean nombrePlacesPresent;
    private boolean dateMiseEnServicePresent;
    private boolean exMarcheLocationPresent;
    private boolean marcheLocationPresent;
    private boolean dateFinLocationPresent;
    private boolean carteCarburantPresent;
    private boolean utilisationPresent;
    private boolean originePresent;
    private boolean gpsPresent;
    private boolean localiteIdPresent;

    @JsonSetter("matricule")
    public void setMatricule(String matricule) {
        this.matriculePresent = true;
        this.matricule = matricule;
    }

    @JsonSetter("marque")
    public void setMarque(String marque) {
        this.marquePresent = true;
        this.marque = marque;
    }

    @JsonSetter("genre")
    public void setGenre(String genre) {
        this.genrePresent = true;
        this.genre = genre;
    }

    @JsonSetter("modeAcquisition")
    public void setModeAcquisition(ModeAcquisition modeAcquisition) {
        this.modeAcquisitionPresent = true;
        this.modeAcquisition = modeAcquisition;
    }

    @JsonSetter("categorie")
    public void setCategorie(CategorieVehicule categorie) {
        this.categoriePresent = true;
        this.categorie = categorie;
    }

    @JsonSetter("carburant")
    public void setCarburant(String carburant) {
        this.carburantPresent = true;
        this.carburant = carburant;
    }

    @JsonSetter("statut")
    public void setStatut(StatutVehicule statut) {
        this.statutPresent = true;
        this.statut = statut;
    }

    @JsonSetter("kilometrage")
    public void setKilometrage(Integer kilometrage) {
        this.kilometragePresent = true;
        this.kilometrage = kilometrage;
    }

    @JsonSetter("nombrePlaces")
    public void setNombrePlaces(Integer nombrePlaces) {
        this.nombrePlacesPresent = true;
        this.nombrePlaces = nombrePlaces;
    }

    @JsonSetter("dateMiseEnService")
    public void setDateMiseEnService(LocalDate dateMiseEnService) {
        this.dateMiseEnServicePresent = true;
        this.dateMiseEnService = dateMiseEnService;
    }

    @JsonSetter("exMarcheLocation")
    public void setExMarcheLocation(String exMarcheLocation) {
        this.exMarcheLocationPresent = true;
        this.exMarcheLocation = exMarcheLocation;
    }

    @JsonSetter("marcheLocation")
    public void setMarcheLocation(String marcheLocation) {
        this.marcheLocationPresent = true;
        this.marcheLocation = marcheLocation;
    }

    @JsonSetter("dateFinLocation")
    public void setDateFinLocation(LocalDate dateFinLocation) {
        this.dateFinLocationPresent = true;
        this.dateFinLocation = dateFinLocation;
    }

    @JsonSetter("carteCarburant")
    public void setCarteCarburant(String carteCarburant) {
        this.carteCarburantPresent = true;
        this.carteCarburant = carteCarburant;
    }

    @JsonSetter("utilisation")
    public void setUtilisation(String utilisation) {
        this.utilisationPresent = true;
        this.utilisation = utilisation;
    }

    @JsonSetter("origine")
    public void setOrigine(String origine) {
        this.originePresent = true;
        this.origine = origine;
    }

    @JsonSetter("gps")
    public void setGps(Boolean gps) {
        this.gpsPresent = true;
        this.gps = gps;
    }

    @JsonSetter("localiteId")
    public void setLocaliteId(String localiteId) {
        this.localiteIdPresent = true;
        this.localiteId = localiteId;
    }

    // Getters

    public String getMatricule() { return matricule; }
    public String getMarque() { return marque; }
    public String getGenre() { return genre; }
    public ModeAcquisition getModeAcquisition() { return modeAcquisition; }
    public CategorieVehicule getCategorie() { return categorie; }
    public String getCarburant() { return carburant; }
    public StatutVehicule getStatut() { return statut; }
    public Integer getKilometrage() { return kilometrage; }
    public Integer getNombrePlaces() { return nombrePlaces; }
    public LocalDate getDateMiseEnService() { return dateMiseEnService; }
    public String getExMarcheLocation() { return exMarcheLocation; }
    public String getMarcheLocation() { return marcheLocation; }
    public LocalDate getDateFinLocation() { return dateFinLocation; }
    public String getCarteCarburant() { return carteCarburant; }
    public String getUtilisation() { return utilisation; }
    public String getOrigine() { return origine; }
    public Boolean getGps() { return gps; }
    public String getLocaliteId() { return localiteId; }

    // Indicateurs de présence

    public boolean isMatriculePresent() { return matriculePresent; }
    public boolean isMarquePresent() { return marquePresent; }
    public boolean isGenrePresent() { return genrePresent; }
    public boolean isModeAcquisitionPresent() { return modeAcquisitionPresent; }
    public boolean isCategoriePresent() { return categoriePresent; }
    public boolean isCarburantPresent() { return carburantPresent; }
    public boolean isStatutPresent() { return statutPresent; }
    public boolean isKilometragePresent() { return kilometragePresent; }
    public boolean isNombrePlacesPresent() { return nombrePlacesPresent; }
    public boolean isDateMiseEnServicePresent() { return dateMiseEnServicePresent; }
    public boolean isExMarcheLocationPresent() { return exMarcheLocationPresent; }
    public boolean isMarcheLocationPresent() { return marcheLocationPresent; }
    public boolean isDateFinLocationPresent() { return dateFinLocationPresent; }
    public boolean isCarteCarburantPresent() { return carteCarburantPresent; }
    public boolean isUtilisationPresent() { return utilisationPresent; }
    public boolean isOriginePresent() { return originePresent; }
    public boolean isGpsPresent() { return gpsPresent; }
    public boolean isLocaliteIdPresent() { return localiteIdPresent; }
}
