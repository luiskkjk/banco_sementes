package hiragi.innovatracker.dto;

import java.time.LocalDate;

public record GuardiaoComunidadeResponseDTO(
        Long idtGuardiaoComunidade,
        Long codGuardiao,
        String nmeGuardiao,
        String cpfGuardiao,
        Long codComunidade,
        String nmeComunidade,
        String nmeMunicipioComunidade,
        String sglUfComunidade,
        String dscPapelComunidade,
        LocalDate dtaVinculoComunidade,
        Boolean flgAtivoVinculo,
        String obsVinculoComunidade
) {}
