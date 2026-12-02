package hiragi.innovatracker.controller;

import hiragi.innovatracker.dto.VariedadeSementeRequestDTO;
import hiragi.innovatracker.dto.VariedadeSementeResponseDTO;
import hiragi.innovatracker.service.TbVariedadeSementeService;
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
@RequestMapping("/api/variedades-semente")
@RequiredArgsConstructor
@Tag(name = "2. Variedades de Semente (tb_variedade_semente)", description = "CRUD da tabela forte de variedades crioulas de sementes")
public class TbVariedadeSementeController {

    private final TbVariedadeSementeService service;

    @Operation(summary = "Listar variedades de semente paginadas")
    @GetMapping
    public ResponseEntity<Page<VariedadeSementeResponseDTO>> listar(
            @ParameterObject @PageableDefault(size = 20, sort = "nmePopularVariedadeSemente", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Pesquisar variedades por nome, adaptabilidade de solo, clima ou categoria")
    @GetMapping("/pesquisa")
    public ResponseEntity<Page<VariedadeSementeResponseDTO>> pesquisar(
            @Parameter(description = "Trecho do nome popular ou científico") @RequestParam(required = false) String nome,
            @Parameter(description = "Tipo de solo") @RequestParam(required = false) String solo,
            @Parameter(description = "Clima ou bioma") @RequestParam(required = false) String clima,
            @Parameter(description = "ID da categoria de semente") @RequestParam(required = false) Long codCategoria,
            @Parameter(description = "Somente variedades ativas (true) ou inativas (false)") @RequestParam(required = false) Boolean ativa,
            @ParameterObject @PageableDefault(size = 20, sort = "nmePopularVariedadeSemente", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return ResponseEntity.ok(service.pesquisar(nome, solo, clima, codCategoria, ativa, pageable));
    }

    @Operation(summary = "Buscar variedade de semente por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Variedade encontrada"),
            @ApiResponse(responseCode = "404", description = "Variedade não encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<VariedadeSementeResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Cadastrar nova variedade crioula de semente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Variedade cadastrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Categoria de semente não encontrada"),
            @ApiResponse(responseCode = "409", description = "Nome popular duplicado")
    })
    @PostMapping
    public ResponseEntity<VariedadeSementeResponseDTO> criar(
            @Valid @RequestBody VariedadeSementeRequestDTO request) {
        VariedadeSementeResponseDTO criada = service.criar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.idtVariedadeSemente())
                .toUri();

        return ResponseEntity.created(location).body(criada);
    }

    @Operation(summary = "Atualizar variedade de semente existente")
    @PutMapping("/{id}")
    public ResponseEntity<VariedadeSementeResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody VariedadeSementeRequestDTO request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @Operation(summary = "Excluir variedade de semente")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
