
package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.enums.StatutVehicule;
import java.util.Collection;
import ma.srmbk.parc_auto.entity.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface VehiculeRepository extends
        JpaRepository<Vehicule, String>,
        JpaSpecificationExecutor<Vehicule> {

    Optional<Vehicule> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);

    boolean existsByMatriculeAndIdNot(String matricule, String id);

    // Genres présents dans le parc (liste « Type de véhicule souhaité »)
    @Query("select distinct v.genre from Vehicule v where v.genre is not null and v.genre <> ''")
    List<String> findDistinctGenres();

    // Tableau de bord du gestionnaire
    long countByLocaliteIdInAndStatut(Collection<String> localiteIds, StatutVehicule statut);
}
