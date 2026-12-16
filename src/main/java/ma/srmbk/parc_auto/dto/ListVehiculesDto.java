
package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ma.srmbk.parc_auto.entity.enums.CategorieVehicule;
import ma.srmbk.parc_auto.entity.enums.ModeAcquisition;
import ma.srmbk.parc_auto.entity.enums.StatutVehicule;

public class ListVehiculesDto {

    @Size(max = 60)
    private String search;

    private StatutVehicule statut;

    private CategorieVehicule categorie;

    private ModeAcquisition modeAcquisition;

    @Size(max = 60)
    private String genre;

    private String localiteId;

    @Min(1)
    private Integer page = 1;

    @Min(1)
    @Max(100)
    private Integer limit = 20;

    @Pattern(regexp = "matricule|marque|genre|modeAcquisition|carburant|gps|statut|utilisation|kilometrage")
    private String sortBy;

    @Pattern(regexp = "ASC|DESC")
    private String sortDir;

    // Getters et Setters

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public StatutVehicule getStatut() {
        return statut;
    }

    public void setStatut(StatutVehicule statut) {
        this.statut = statut;
    }

    public CategorieVehicule getCategorie() {
        return categorie;
    }

    public void setCategorie(CategorieVehicule categorie) {
        this.categorie = categorie;
    }

    public ModeAcquisition getModeAcquisition() {
        return modeAcquisition;
    }

    public void setModeAcquisition(ModeAcquisition modeAcquisition) {
        this.modeAcquisition = modeAcquisition;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getLocaliteId() {
        return localiteId;
    }

    public void setLocaliteId(String localiteId) {
        this.localiteId = localiteId;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = sortDir;
    }
}
