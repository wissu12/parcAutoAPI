
package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.Attribution;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttributionRepository extends JpaRepository<Attribution, String> {

    boolean existsByVehiculeId(String vehiculeId);

}
