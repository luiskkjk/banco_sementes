package hiragi.innovatracker.dto;

import hiragi.innovatracker.validation.CoordenadasCompletas;
import hiragi.innovatracker.validation.PossuiCoordenadas;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@CoordenadasCompletas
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

        @Schema(description = "Bioma brasileiro", example = "Cerrado",
                allowableValues = {"Amazônia", "Caatinga", "Cerrado", "Mata Atlântica", "Pampa", "Pantanal"})
        @NotBlank(message = "O bioma é obrigatório")
        @Pattern(regexp = "(?i)Amaz[ôo]nia|Caatinga|Cerrado|Mata Atl[âa]ntica|Pampa|Pantanal",
                message = "Bioma inválido. Use: Amazônia, Caatinga, Cerrado, Mata Atlântica, Pampa ou Pantanal")
        String dscBiomaComunidade,

        @Schema(description = "Latitude em graus decimais (opcional, mas deve vir com a longitude)", example = "-15.67")
        @DecimalMin(value = "-33.76", message = "Latitude fora do território brasileiro")
        @DecimalMax(value = "5.28", message = "Latitude fora do território brasileiro")
        @Digits(integer = 2, fraction = 6, message = "Use no máximo 6 casas decimais")
        BigDecimal vlrLatitudeComunidade,

        @Schema(description = "Longitude em graus decimais (opcional, mas deve vir com a latitude)", example = "-48.20")
        @DecimalMin(value = "-73.99", message = "Longitude fora do território brasileiro")
        @DecimalMax(value = "-28.83", message = "Longitude fora do território brasileiro")
        @Digits(integer = 2, fraction = 6, message = "Use no máximo 6 casas decimais")
        BigDecimal vlrLongitudeComunidade
) implements PossuiCoordenadas {

    @Override
    public BigDecimal latitude() {
        return vlrLatitudeComunidade;
    }

    @Override
    public BigDecimal longitude() {
        return vlrLongitudeComunidade;
    }
}
