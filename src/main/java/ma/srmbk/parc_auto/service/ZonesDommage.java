package ma.srmbk.parc_auto.service;

import java.util.Map;
import java.util.Set;

/**
 * Zones du schéma de dommages (vue de dessus du véhicule).
 * Le front affiche les libellés ; la base stocke le code.
 */
public final class ZonesDommage {

    public static final Set<String> CODES = Set.of(
            "PARE_CHOCS_AVANT",
            "CAPOT",
            "PARE_BRISE",
            "TOIT",
            "LUNETTE_ARRIERE",
            "COFFRE",
            "PARE_CHOCS_ARRIERE",
            "AILE_AVANT_GAUCHE",
            "AILE_AVANT_DROITE",
            "PORTE_AVANT_GAUCHE",
            "PORTE_AVANT_DROITE",
            "PORTE_ARRIERE_GAUCHE",
            "PORTE_ARRIERE_DROITE",
            "AILE_ARRIERE_GAUCHE",
            "AILE_ARRIERE_DROITE",
            "RETROVISEUR_GAUCHE",
            "RETROVISEUR_DROIT",
            "ROUE_AVANT_GAUCHE",
            "ROUE_AVANT_DROITE",
            "ROUE_ARRIERE_GAUCHE",
            "ROUE_ARRIERE_DROITE",
            // Hors schéma : mécanique, voyant, pneus, équipement…
            "AUTRE"
    );

    private static final Map<String, String> LIBELLES = Map.ofEntries(
            Map.entry("PARE_CHOCS_AVANT", "Pare-chocs avant"),
            Map.entry("CAPOT", "Capot"),
            Map.entry("PARE_BRISE", "Pare-brise"),
            Map.entry("TOIT", "Toit"),
            Map.entry("LUNETTE_ARRIERE", "Lunette arrière"),
            Map.entry("COFFRE", "Coffre"),
            Map.entry("PARE_CHOCS_ARRIERE", "Pare-chocs arrière"),
            Map.entry("AILE_AVANT_GAUCHE", "Aile avant gauche"),
            Map.entry("AILE_AVANT_DROITE", "Aile avant droite"),
            Map.entry("PORTE_AVANT_GAUCHE", "Porte avant gauche"),
            Map.entry("PORTE_AVANT_DROITE", "Porte avant droite"),
            Map.entry("PORTE_ARRIERE_GAUCHE", "Porte arrière gauche"),
            Map.entry("PORTE_ARRIERE_DROITE", "Porte arrière droite"),
            Map.entry("AILE_ARRIERE_GAUCHE", "Aile arrière gauche"),
            Map.entry("AILE_ARRIERE_DROITE", "Aile arrière droite"),
            Map.entry("RETROVISEUR_GAUCHE", "Rétroviseur gauche"),
            Map.entry("RETROVISEUR_DROIT", "Rétroviseur droit"),
            Map.entry("ROUE_AVANT_GAUCHE", "Roue avant gauche"),
            Map.entry("ROUE_AVANT_DROITE", "Roue avant droite"),
            Map.entry("ROUE_ARRIERE_GAUCHE", "Roue arrière gauche"),
            Map.entry("ROUE_ARRIERE_DROITE", "Roue arrière droite"),
            Map.entry("AUTRE", "Autre problème")
    );

    private ZonesDommage() {
    }

    public static String libelle(String code) {
        return LIBELLES.getOrDefault(code, code);
    }

    public static boolean estValide(String code) {
        return code != null && CODES.contains(code);
    }
}
