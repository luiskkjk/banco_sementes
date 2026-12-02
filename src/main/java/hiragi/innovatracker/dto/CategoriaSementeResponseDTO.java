package hiragi.innovatracker.dto;

import hiragi.innovatracker.model.TdCategoriaSemente;

public record CategoriaSementeResponseDTO(
        Long idtCategoriaSemente,
        String sglCategoriaSemente,
        String nmeCategoriaSemente,
        String dscCategoriaSemente
) {
    public static CategoriaSementeResponseDTO from(TdCategoriaSemente entity) {
        return new CategoriaSementeResponseDTO(
                entity.getIdtCategoriaSemente(),
                entity.getSglCategoriaSemente(),
                entity.getNmeCategoriaSemente(),
                entity.getDscCategoriaSemente()
        );
    }
}
