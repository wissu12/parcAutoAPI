
package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.Utilisateur;
import ma.srmbk.parc_auto.entity.enums.Role;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository
        extends JpaRepository<Utilisateur, String> {

    // Recherche pour la connexion
    Optional<Utilisateur> findByMatricule(String matricule);

    // Vérification de l'existence d'un matricule
    boolean existsByMatricule(String matricule);

    Optional<Utilisateur> findByEmail(String email);

    // Liste des gestionnaires actifs
    List<Utilisateur> findByRoleAndActifTrueOrderByNomAscPrenomAsc(Role role);


    boolean existsByEmail(String email);

    // Vérification d'unicité lors d'une modification
    boolean existsByMatriculeAndIdNot(String matricule, String id);

    boolean existsByEmailAndIdNot(String email, String id);

    // Liste des utilisateurs
    List<Utilisateur> findAllByOrderByNomAscPrenomAsc();


    // Recherche d'un gestionnaire actif
    Optional<Utilisateur> findByIdAndRoleAndActifTrue(
            String id,
            Role role
    );
    long countByEntite_Id(String entiteId);


    // Recherche par entité
    List<Utilisateur> findByEntiteIdOrderByNomAscPrenomAsc(String entiteId);

    // Recherche par rôle
    List<Utilisateur> findByRoleOrderByNomAscPrenomAsc(Role role);

    // Vérification des utilisateurs rattachés à une entité
    boolean existsByEntiteId(String entiteId);


}
