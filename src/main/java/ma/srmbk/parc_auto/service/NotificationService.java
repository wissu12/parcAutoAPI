package ma.srmbk.parc_auto.service;

import ma.srmbk.parc_auto.dto.NotificationDto;
import ma.srmbk.parc_auto.entity.Notification;
import ma.srmbk.parc_auto.entity.Utilisateur;
import ma.srmbk.parc_auto.repository.NotificationRepository;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;

@Service
@Transactional
public class NotificationService {

    public static final String PROBLEME_SIGNALE = "PROBLEME_SIGNALE";
    public static final String PROBLEME_RESOLU = "PROBLEME_RESOLU";
    public static final String PROBLEME_SUIVI = "PROBLEME_SUIVI";

    private static final int LIMITE = 30;

    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UtilisateurRepository utilisateurRepository) {
        this.notificationRepository = notificationRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /** Envoie la même notification à chaque destinataire (sans doublon). */
    public void notifier(Collection<String> destinataires, String type, String titre,
                         String message, String lien, String demandeId) {

        for (String destinataire : new LinkedHashSet<>(destinataires)) {
            if (destinataire == null) {
                continue;
            }
            Notification notification = new Notification();
            notification.setDestinataireId(destinataire);
            notification.setType(type);
            notification.setTitre(tronquer(titre, 160));
            notification.setMessage(tronquer(message, 500));
            notification.setLien(lien);
            notification.setDemandeId(demandeId);
            notificationRepository.save(notification);
        }
    }

    @Transactional(readOnly = true)
    public NotificationDto.ListeDto mesNotifications() {
        String moi = getUtilisateurConnecte().getId();
        return new NotificationDto.ListeDto(
                notificationRepository.findByDestinataireIdOrderByCreatedAtDesc(moi, PageRequest.of(0, LIMITE))
                        .stream().map(this::toDto).toList(),
                notificationRepository.countByDestinataireIdAndLueFalse(moi));
    }

    public void marquerLue(String id) {
        String moi = getUtilisateurConnecte().getId();
        Notification notification = notificationRepository.findByIdAndDestinataireId(id, moi)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification introuvable."));
        notification.setLue(true);
        notificationRepository.save(notification);
    }

    public void marquerToutesLues() {
        notificationRepository.marquerToutesLues(getUtilisateurConnecte().getId());
    }

    private NotificationDto toDto(Notification n) {
        return new NotificationDto(n.getId(), n.getType(), n.getTitre(), n.getMessage(), n.getLien(),
                n.getDemandeId(), Boolean.TRUE.equals(n.getLue()), n.getCreatedAt());
    }

    private String tronquer(String texte, int max) {
        return texte == null || texte.length() <= max ? texte : texte.substring(0, max - 1) + "…";
    }

    private Utilisateur getUtilisateurConnecte() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || Objects.equals(authentication.getName(), "anonymousUser")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentification obligatoire.");
        }
        return utilisateurRepository.findByMatricule(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable."));
    }
}
