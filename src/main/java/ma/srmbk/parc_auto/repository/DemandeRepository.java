package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.Demande;
import ma.srmbk.parc_auto.entity.enums.StatutDemande;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DemandeRepository extends
        JpaRepository<Demande, String>,
        JpaSpecificationExecutor<Demande> {

    // Dernier numéro de suivi d'une année, pour générer le suivant
    Optional<Demande> findTopByNumeroSuiviStartingWithOrderByNumeroSuiviDesc(String prefixe);

    boolean existsByNumeroSuivi(String numeroSuivi);

    // Compteurs de l'écran d'accueil de l'agent
    long countByAgentIdAndStatutIn(String agentId, Collection<StatutDemande> statuts);

    // « Mes missions » : demandes de l'agent avec un véhicule attribué
    List<Demande> findByAgentIdAndStatutInOrderByDateDepartDesc(
            String agentId, Collection<StatutDemande> statuts);

    // Nombre d'attributions actives du véhicule qui chevauchent la période
    @Query("""
            select count(d)
            from Demande d
            join d.attribution a
            where a.vehiculeId = :vehiculeId
              and d.id <> :demandeId
              and d.statut in :statutsActifs
              and d.dateDepart < :fin
              and d.dateRetourPrevue > :debut
            """)
    long compterAttributionsChevauchantes(
            @Param("vehiculeId") String vehiculeId,
            @Param("demandeId") String demandeId,
            @Param("statutsActifs") Collection<StatutDemande> statutsActifs,
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );
}