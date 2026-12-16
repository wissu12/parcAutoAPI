package ma.srmbk.parc_auto.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ma.srmbk.parc_auto.entity.enums.StatutDemande;

/**
 * Filtres des listes de demandes : statut, recherche et pagination.
 */
public class ListDemandesDto {

    @Size(max = 60)
    private String search;

    private StatutDemande statut;

    // « en-cours » (demandes actives) ou « historique » (clôturées, refusées, annulées)
    @Pattern(regexp = "en-cours|historique")
    private String vue;

    // Tri : createdAt, numeroSuivi, dateDepart, destination, statut
    @Pattern(regexp = "createdAt|numeroSuivi|dateDepart|destination|statut")
    private String sortBy;

    @Pattern(regexp = "(?i)asc|desc")
    private String sortDir;

    @Min(1)
    private Integer page = 1;

    @Min(1)
    @Max(100)
    private Integer limit = 20;

    // Getters et Setters

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public String getVue() {
        return vue;
    }

    public void setVue(String vue) {
        this.vue = vue;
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
}