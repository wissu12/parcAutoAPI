
package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.Localite;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LocaliteRepository extends JpaRepository<Localite, String> {

    @EntityGraph(attributePaths = {"gestionnaire"})
    List<Localite> findAllByOrderByNomAsc();

    Optional<Localite> findByCode(String code);

    Optional<Localite> findByNom(String nom);

    boolean existsByCode(String code);

    boolean existsByNom(String nom);
    List<Localite> findByGestionnaireIdOrderByNomAsc(String gestionnaireId);

}
