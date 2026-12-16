package ma.srmbk.parc_auto.dto;

import ma.srmbk.parc_auto.entity.enums.CategorieVehicule;

/**
 * Véhicule proposé au gestionnaire dans « Traiter une demande ».
 * typeSouhaite : correspond au type demandé (badge « Type souhaité »).
 * placesInsuffisantes : moins de places que de passagers.
 */
public record VehiculeDisponibleDto(
        String id,
        String matricule,
        String marque,
        String genre,
        CategorieVehicule categorie,
        String carburant,
        Integer nombrePlaces,
        Integer kilometrage,
        boolean typeSouhaite,
        boolean placesInsuffisantes
) {
}