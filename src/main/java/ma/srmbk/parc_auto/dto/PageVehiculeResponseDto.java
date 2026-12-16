
package ma.srmbk.parc_auto.dto;

import java.util.List;

public record PageVehiculeResponseDto(
        List<VehiculeResponseDto> data,
        long total,
        int page,
        int limit,
        int totalPages
) {
}
