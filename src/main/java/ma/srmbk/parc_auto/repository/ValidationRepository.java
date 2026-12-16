package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.Validation;
import ma.srmbk.parc_auto.entity.enums.DecisionValidation;
import ma.srmbk.parc_auto.entity.enums.EtapeValidation;
import ma.srmbk.parc_auto.entity.enums.StatutDemande;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ValidationRepository extends JpaRepository<Validation, String> {

    // Circuit de validation d'une demande, dans l'ordre
    @EntityGraph(attributePaths = {"validateur"})
    List<Validation> findByDemandeIdOrderByOrdreAscCreatedAtAsc(String demandeId);

    // Validation en attente d'une étape donnée pour une demande
    Optional<Validation> findFirstByDemandeIdAndEtapeAndDecision(
            String demandeId,
            EtapeValidation etape,
            DecisionValidation decision
    );

    // Validations N1 en attente confiées à un validateur
    @Query("""
            select v
            from Validation v
            join v.demande d
            where v.validateurId = :validateurId
              and v.etape = :etape
              and v.decision = :decision
              and d.statut = :statut
            """)
    List<Validation> findEnAttentePourValidateur(
            @Param("validateurId") String validateurId,
            @Param("etape") EtapeValidation etape,
            @Param("decision") DecisionValidation decision,
            @Param("statut") StatutDemande statut
    );
}