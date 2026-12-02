package hiragi.innovatracker.dto;

import java.math.BigDecimal;

public record ComunidadeResponseDTO(
        Long idtComunidade,
        String nmeComunidade,
        String nmeMunicipioComunidade,
        String sglUfComunidade,
        String dscBiomaComunidade,
        BigDecimal vlrLatitudeComunidade,
        BigDecimal vlrLongitudeComunidade
) {}
