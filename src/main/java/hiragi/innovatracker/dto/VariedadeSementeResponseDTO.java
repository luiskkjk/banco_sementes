package hiragi.innovatracker.dto;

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
) {}
