
package ma.srmbk.parc_auto.repository;

import java.util.List;
import ma.srmbk.parc_auto.entity.Attribution;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttributionRepository extends JpaRepository<Attribution, String> {

    boolean existsByVehiculeId(String vehiculeId);

    // Fiche véhicule : toutes les attributions, la plus récente d'abord
    List<Attribution> findByVehiculeIdOrderByDateAttributionDesc(String vehiculeId);

}
