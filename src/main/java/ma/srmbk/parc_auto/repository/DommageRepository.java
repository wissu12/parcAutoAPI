package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.Dommage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DommageRepository extends JpaRepository<Dommage, String> {

    List<Dommage> findByEtatVehiculeIdInOrderByCreatedAtAsc(Collection<String> etatIds);
    boolean existsByEtatVehiculeId(String etatVehiculeId);
}
