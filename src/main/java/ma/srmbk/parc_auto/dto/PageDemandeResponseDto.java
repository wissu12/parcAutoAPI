package ma.srmbk.parc_auto.dto;

import java.util.List;

public record PageDemandeResponseDto(
        List<DemandeResponseDto> data,
        long total,
        int page,
        int limit,
        int totalPages
) {
}