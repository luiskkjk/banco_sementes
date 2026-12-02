package hiragi.innovatracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record GuardiaoComunidadeRequestDTO(

        @Schema(description = "ID do guardião (tb_guardiao)", example = "1")
        @NotNull(message = "O código do guardião é obrigatório")
        @Positive(message = "O código do guardião deve ser positivo")
        Long codGuardiao,

        @Schema(description = "ID da comunidade rural (tb_comunidade)", example = "1")
        @NotNull(message = "O código da comunidade é obrigatório")
        @Positive(message = "O código da comunidade deve ser positivo")
        Long codComunidade,

        @Schema(description = "Papel desempenhado pelo guardião na comunidade", example = "Coordenador do Banco Comunitário")
        @NotBlank(message = "O papel na comunidade é obrigatório")
        @Size(max = 100, message = "O papel deve ter no máximo 100 caracteres")
        String dscPapelComunidade,

        @Schema(description = "Data de início do vínculo com a comunidade", example = "2024-03-15")
        @NotNull(message = "A data de vínculo é obrigatória")
        @PastOrPresent(message = "A data de vínculo não pode ser futura")
        LocalDate dtaVinculoComunidade,

        @Schema(description = "Indica se o vínculo está ativo", example = "true")
        Boolean flgAtivoVinculo,

        @Schema(description = "Observações adicionais sobre a atuação do guardião", example = "Responsável pela guarda das variedades de milho e feijão.")
        @Size(max = 250, message = "A observação deve ter no máximo 250 caracteres")
        String obsVinculoComunidade
) {}
