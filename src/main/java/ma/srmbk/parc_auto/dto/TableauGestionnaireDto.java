package ma.srmbk.parc_auto.dto;

/**
 * Tableau de bord du gestionnaire : compteurs du jour
 * et statistiques de ses localités sur la période choisie.
 */
public record TableauGestionnaireDto(
        long demandesATraiter,
        long vehiculesDisponibles,
        long vehiculesEnMission,
        long retoursAControler,
        // Problèmes signalés par les agents à la récupération, non résolus
        long problemesSignales,
        int periodeJours,
        long missions,
        long kilometres,
        long demandes,
        long demandesRefusees,
        // Durée moyenne prévue d'une mission, en heures (null sans mission)
        Double dureeMoyenneHeures,
        Double passagersMoyens
) {
}
