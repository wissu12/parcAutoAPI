package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.EtatVehicule;
import ma.srmbk.parc_auto.entity.enums.TypeEtat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EtatVehiculeRepository extends JpaRepository<EtatVehicule, String> {

    Optional<EtatVehicule> findFirstByAttributionIdAndType(String attributionId, TypeEtat type);

    boolean existsByAttributionIdAndType(String attributionId, TypeEtat type);

    List<EtatVehicule> findByAttributionIdIn(Collection<String> attributionIds);

    /** Contrôles (départ / retour) des missions de ces localités, du plus récent au plus ancien. */
    @Query("""
            select e from EtatVehicule e
              join fetch e.attribution a
              join fetch a.vehicule v
              join fetch a.demande d
              join fetch e.auteur
              left join fetch e.verificateur
              left join fetch a.gestionnaire
              left join fetch d.entite
              left join fetch d.localite
            where d.localiteId in :localites
              and e.dateSaisie >= :du and e.dateSaisie < :au
            order by e.dateSaisie desc
            """)
    List<EtatVehicule> controles(
            @Param("localites") Collection<String> localites,
            @Param("du") LocalDateTime du,
            @Param("au") LocalDateTime au);
}
