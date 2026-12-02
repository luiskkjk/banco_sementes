package hiragi.innovatracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record VariedadeSementeRequestDTO(

        @Schema(description = "ID da categoria de semente (td_categoria_semente)", example = "1")
        @NotNull(message = "O código da categoria de semente é obrigatório")
        @Positive(message = "O código da categoria de semente deve ser positivo")
        Long codCategoriaSemente,

        @Schema(description = "Nome popular da variedade crioula", example = "Milho Crioulo Asteca")
        @NotBlank(message = "O nome popular é obrigatório")
        @Size(max = 100, message = "O nome popular deve ter no máximo 100 caracteres")
        String nmePopularVariedadeSemente,

        @Schema(description = "Nome científico da espécie", example = "Zea mays L.")
        @NotBlank(message = "O nome científico é obrigatório")
        @Size(max = 120, message = "O nome científico deve ter no máximo 120 caracteres")
        String nmeCientificoVariedadeSemente,

        @Schema(description = "Adaptabilidade de solo", example = "Latossolo Vermelho-Amarelo bem drenado")
        @NotBlank(message = "A adaptabilidade de solo é obrigatória")
        @Size(max = 120, message = "A adaptabilidade de solo deve ter no máximo 120 caracteres")
        String dscAdaptabilidadeSolo,

        @Schema(description = "Adaptabilidade climática", example = "Tropical Semiúmido / Cerrado")
        @NotBlank(message = "A adaptabilidade climática é obrigatória")
        @Size(max = 120, message = "A adaptabilidade climática deve ter no máximo 120 caracteres")
        String dscAdaptabilidadeClima,

        @Schema(description = "Ciclo médio até a colheita em dias", example = "110")
        @NotNull(message = "O ciclo em dias é obrigatório")
        @Min(value = 15, message = "O ciclo mínimo deve ser de 15 dias")
        @Max(value = 3650, message = "O ciclo máximo deve ser de 3650 dias")
        Integer qtdCicloDias,

        @Schema(description = "Observações agronômicas e culturais", example = "Alta resistência à seca e excelente empalhamento.")
        String obsVariedadeSemente,

        @Schema(description = "Indica se a variedade está ativa no catálogo", example = "true")
        Boolean flgAtivaVariedadeSemente
) {}
