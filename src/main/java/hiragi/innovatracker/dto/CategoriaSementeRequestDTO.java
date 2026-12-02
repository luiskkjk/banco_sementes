package hiragi.innovatracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaSementeRequestDTO(

        @Schema(description = "Sigla única da categoria de semente", example = "GRAO")
        @NotBlank(message = "A sigla da categoria é obrigatória")
        @Size(max = 10, message = "A sigla deve ter no máximo 10 caracteres")
        String sglCategoriaSemente,

        @Schema(description = "Nome da categoria de semente", example = "Grãos")
        @NotBlank(message = "O nome da categoria é obrigatório")
        @Size(max = 80, message = "O nome deve ter no máximo 80 caracteres")
        String nmeCategoriaSemente,

        @Schema(description = "Descrição detalhada da categoria", example = "Sementes crioulas de cereais e leguminosas como milho, feijão e arroz.")
        @NotBlank(message = "A descrição da categoria é obrigatória")
        @Size(max = 200, message = "A descrição deve ter no máximo 200 caracteres")
        String dscCategoriaSemente
) {}
