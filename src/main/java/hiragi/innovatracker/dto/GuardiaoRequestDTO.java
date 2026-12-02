package hiragi.innovatracker.dto;

import hiragi.innovatracker.validation.Cpf;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record GuardiaoRequestDTO(

        @Schema(description = "Nome completo do guardião", example = "Maria das Dores Silva")
        @NotBlank(message = "O nome do guardião é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nmeGuardiao,

        @Schema(description = "CPF, com ou sem máscara", example = "529.982.247-25")
        @NotBlank(message = "O CPF é obrigatório")
        @Cpf
        String cpfGuardiao,

        @Schema(description = "E-mail único do guardião", example = "maria@exemplo.org")
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 100, message = "O e-mail deve ter no máximo 100 caracteres")
        String emlGuardiao,

        @Schema(description = "Data de nascimento", example = "1972-05-14")
        @NotNull(message = "A data de nascimento é obrigatória")
        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate dtaNascimentoGuardiao,

        @Schema(description = "Propriedade ou local de cultivo", example = "Sítio Boa Esperança - Gleba 04")
        @NotBlank(message = "A descrição da propriedade é obrigatória")
        @Size(max = 150, message = "A propriedade deve ter no máximo 150 caracteres")
        String dscPropriedadeGuardiao,

        @Schema(description = "Guardião ativo? Se omitido: true na criação; na atualização, mantém o valor atual", example = "true")
        Boolean flgAtivoGuardiao
) {}
