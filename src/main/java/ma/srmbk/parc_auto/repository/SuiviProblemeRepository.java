package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.SuiviProbleme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SuiviProblemeRepository extends JpaRepository<SuiviProbleme, String> {

    List<SuiviProbleme> findByDemandeIdOrderByCreatedAtAsc(String demandeId);
}
