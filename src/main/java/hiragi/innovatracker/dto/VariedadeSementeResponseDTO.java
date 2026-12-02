package hiragi.innovatracker.dto;

import hiragi.innovatracker.model.TbVariedadeSemente;

import java.time.LocalDateTime;

public record VariedadeSementeResponseDTO(
        Long idtVariedadeSemente,
        Long codCategoriaSemente,
        String sglCategoriaSemente,
        String nmeCategoriaSemente,
        String nmePopularVariedadeSemente,
        String nmeCientificoVariedadeSemente,
        String dscAdaptabilidadeSolo,
        String dscAdaptabilidadeClima,
        Integer qtdCicloDias,
        String obsVariedadeSemente,
        Boolean flgAtivaVariedadeSemente,
        LocalDateTime dttCriacaoVariedadeSemente
) {
    public static VariedadeSementeResponseDTO from(TbVariedadeSemente entity) {
        return new VariedadeSementeResponseDTO(
                entity.getIdtVariedadeSemente(),
                entity.getTdCategoriaSemente() != null ? entity.getTdCategoriaSemente().getIdtCategoriaSemente() : null,
                entity.getTdCategoriaSemente() != null ? entity.getTdCategoriaSemente().getSglCategoriaSemente() : null,
                entity.getTdCategoriaSemente() != null ? entity.getTdCategoriaSemente().getNmeCategoriaSemente() : null,
                entity.getNmePopularVariedadeSemente(),
                entity.getNmeCientificoVariedadeSemente(),
                entity.getDscAdaptabilidadeSolo(),
                entity.getDscAdaptabilidadeClima(),
                entity.getQtdCicloDias(),
                entity.getObsVariedadeSemente(),
                entity.getFlgAtivaVariedadeSemente(),
                entity.getDttCriacaoVariedadeSemente()
        );
    }
}
