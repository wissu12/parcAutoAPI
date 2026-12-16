package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.PhotoEtat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PhotoEtatRepository extends JpaRepository<PhotoEtat, String> {

    List<PhotoEtat> findByEtatVehiculeIdInOrderByCreatedAtAsc(Collection<String> etatIds);
}
