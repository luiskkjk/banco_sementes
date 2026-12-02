package hiragi.innovatracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ComunidadeRequestDTO(

        @Schema(description = "Nome único da comunidade rural", example = "Assentamento Chapadinha")
        @NotBlank(message = "O nome da comunidade é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nmeComunidade,

        @Schema(description = "Município onde a comunidade está localizada", example = "Brazlândia")
        @NotBlank(message = "O município é obrigatório")
        @Size(max = 80, message = "O município deve ter no máximo 80 caracteres")
        String nmeMunicipioComunidade,

        @Schema(description = "Sigla da UF", example = "DF")
        @NotBlank(message = "A UF é obrigatória")
        @Pattern(regexp = "(?i)AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO",
                message = "UF inválida")
        String sglUfComunidade,

        @Schema(description = "Bioma predominante", example = "Cerrado")
        @NotBlank(message = "O bioma é obrigatório")
        @Size(max = 60, message = "O bioma deve ter no máximo 60 caracteres")
        String dscBiomaComunidade
) {}
