package hiragi.innovatracker.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record GuardiaoResponseDTO(
        Long idtGuardiao,
        String nmeGuardiao,
        String cpfGuardiao,
        String emlGuardiao,
        LocalDate dtaNascimentoGuardiao,
        String dscPropriedadeGuardiao,
        Boolean flgAtivoGuardiao,
        LocalDateTime dttCriacaoGuardiao
) {}
