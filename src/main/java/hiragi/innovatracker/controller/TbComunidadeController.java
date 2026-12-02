package hiragi.innovatracker.controller;

import hiragi.innovatracker.dto.ComunidadeRequestDTO;
import hiragi.innovatracker.dto.ComunidadeResponseDTO;
import hiragi.innovatracker.service.TbComunidadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/comunidades")
@RequiredArgsConstructor
@Tag(name = "4. Comunidades (tb_comunidade)", description = "CRUD da tabela forte de comunidades rurais")
public class TbComunidadeController {

    private final TbComunidadeService service;

    @Operation(summary = "Listar comunidades paginadas, com filtros opcionais por nome e UF")
    @GetMapping
    public ResponseEntity<Page<ComunidadeResponseDTO>> listar(
            @Parameter(description = "Trecho do nome", example = "assent") @RequestParam(required = false) String nome,
            @Parameter(description = "Sigla da UF", example = "DF") @RequestParam(required = false) String uf,
            @ParameterObject @PageableDefault(size = 20, sort = "nmeComunidade", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return ResponseEntity.ok(service.listar(nome, uf, pageable));
    }

    @Operation(summary = "Buscar comunidade por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comunidade encontrada"),
            @ApiResponse(responseCode = "404", description = "Comunidade não encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ComunidadeResponseDTO> buscarPorId(
            @Parameter(description = "ID da comunidade", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Criar nova comunidade")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Comunidade criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "Nome duplicado")
    })
    @PostMapping
    public ResponseEntity<ComunidadeResponseDTO> criar(@Valid @RequestBody ComunidadeRequestDTO request) {
        ComunidadeResponseDTO criada = service.criar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.idtComunidade())
                .toUri();

        return ResponseEntity.created(location).body(criada);
    }

    @Operation(summary = "Atualizar comunidade existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comunidade atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Comunidade não encontrada"),
            @ApiResponse(responseCode = "409", description = "Nome duplicado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ComunidadeResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ComunidadeRequestDTO request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @Operation(summary = "Excluir comunidade")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Comunidade excluída"),
            @ApiResponse(responseCode = "404", description = "Comunidade não encontrada"),
            @ApiResponse(responseCode = "409", description = "Comunidade possui guardiões vinculados")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
