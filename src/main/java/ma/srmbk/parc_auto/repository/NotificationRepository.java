package ma.srmbk.parc_auto.repository;

import ma.srmbk.parc_auto.entity.Notification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, String> {

    List<Notification> findByDestinataireIdOrderByCreatedAtDesc(String destinataireId, Pageable pageable);

    List<Notification> findByDemandeIdAndTypeOrderByCreatedAtAsc(String demandeId, String type);

    long countByDestinataireIdAndLueFalse(String destinataireId);

    Optional<Notification> findByIdAndDestinataireId(String id, String destinataireId);

    @Modifying
    @Query("update Notification n set n.lue = true where n.destinataireId = :destinataireId and n.lue = false")
    int marquerToutesLues(@Param("destinataireId") String destinataireId);
}
