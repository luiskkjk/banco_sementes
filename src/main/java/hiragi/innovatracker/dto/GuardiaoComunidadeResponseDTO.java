package hiragi.innovatracker.dto;

import hiragi.innovatracker.model.TaGuardiaoComunidade;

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
) {
    public static GuardiaoComunidadeResponseDTO from(TaGuardiaoComunidade entity) {
        return new GuardiaoComunidadeResponseDTO(
                entity.getIdtGuardiaoComunidade(),
                entity.getTbGuardiao() != null ? entity.getTbGuardiao().getIdtGuardiao() : null,
                entity.getTbGuardiao() != null ? entity.getTbGuardiao().getNmeGuardiao() : null,
                entity.getTbGuardiao() != null ? entity.getTbGuardiao().getCpfGuardiao() : null,
                entity.getTbComunidade() != null ? entity.getTbComunidade().getIdtComunidade() : null,
                entity.getTbComunidade() != null ? entity.getTbComunidade().getNmeComunidade() : null,
                entity.getTbComunidade() != null ? entity.getTbComunidade().getNmeMunicipioComunidade() : null,
                entity.getTbComunidade() != null ? entity.getTbComunidade().getSglUfComunidade() : null,
                entity.getDscPapelComunidade(),
                entity.getDtaVinculoComunidade(),
                entity.getFlgAtivoVinculo(),
                entity.getObsVinculoComunidade()
        );
    }
}
