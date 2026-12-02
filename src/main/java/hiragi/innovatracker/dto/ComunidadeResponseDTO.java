package hiragi.innovatracker.dto;

import hiragi.innovatracker.model.TbComunidade;

public record ComunidadeResponseDTO(
        Long idtComunidade,
        String nmeComunidade,
        String nmeMunicipioComunidade,
        String sglUfComunidade,
        String dscBiomaComunidade
) {
    public static ComunidadeResponseDTO from(TbComunidade entity) {
        return new ComunidadeResponseDTO(
                entity.getIdtComunidade(),
                entity.getNmeComunidade(),
                entity.getNmeMunicipioComunidade(),
                entity.getSglUfComunidade(),
                entity.getDscBiomaComunidade()
        );
    }
}
