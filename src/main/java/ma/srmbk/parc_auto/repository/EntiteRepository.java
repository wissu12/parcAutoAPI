
package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.Entite;
import ma.srmbk.parc_auto.entity.enums.TypeEntite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EntiteRepository extends JpaRepository<Entite, String> {

    // Liste des entités triées par nom
    List<Entite> findAllByOrderByNomAsc();

    // Entités actives (formulaire d'inscription publique)
    List<Entite> findByActifTrueOrderByNomAsc();

    // Recherche par type (notamment pour vérifier l'unicité de la DG)
    Optional<Entite> findByType(TypeEntite type);

    // Vérifier l'existence d'une autre DG lors d'une modification
    boolean existsByTypeAndIdNot(TypeEntite type, String id);

    // Récupérer les enfants directs d'une entité
    List<Entite> findByParentId(String parentId);

    // Compter les enfants directs
    long countByParentId(String parentId);

    // Entités dont l'utilisateur est le responsable
    List<Entite> findByResponsableId(String responsableId);

    boolean existsByResponsableId(String responsableId);
}
