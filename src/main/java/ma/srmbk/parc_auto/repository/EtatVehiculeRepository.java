package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.EtatVehicule;
import ma.srmbk.parc_auto.entity.enums.TypeEtat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EtatVehiculeRepository extends JpaRepository<EtatVehicule, String> {

    Optional<EtatVehicule> findFirstByAttributionIdAndType(String attributionId, TypeEtat type);

    boolean existsByAttributionIdAndType(String attributionId, TypeEtat type);

    List<EtatVehicule> findByAttributionIdIn(Collection<String> attributionIds);
}
