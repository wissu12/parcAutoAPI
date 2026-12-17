package ma.srmbk.parc_auto.dto;

import java.time.LocalDateTime;
import java.util.List;

public record NotificationDto(
        String id,
        String type,
        String titre,
        String message,
        String lien,
        String demandeId,
        boolean lue,
        LocalDateTime createdAt
) {

    /** Dernières notifications et nombre de non lues (pour le badge de la cloche). */
    public record ListeDto(List<NotificationDto> notifications, long nonLues) {
    }
}
