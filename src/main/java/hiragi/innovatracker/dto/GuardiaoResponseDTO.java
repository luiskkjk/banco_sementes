package hiragi.innovatracker.dto;

import hiragi.innovatracker.model.TbGuardiao;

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
) {
    public static GuardiaoResponseDTO from(TbGuardiao entity) {
        return new GuardiaoResponseDTO(
                entity.getIdtGuardiao(),
                entity.getNmeGuardiao(),
                entity.getCpfGuardiao(),
                entity.getEmlGuardiao(),
                entity.getDtaNascimentoGuardiao(),
                entity.getDscPropriedadeGuardiao(),
                entity.getFlgAtivoGuardiao(),
                entity.getDttCriacaoGuardiao()
        );
    }
}
