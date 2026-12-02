package hiragi.innovatracker.controller;

import hiragi.innovatracker.dto.CategoriaSementeRequestDTO;
import hiragi.innovatracker.dto.CategoriaSementeResponseDTO;
import hiragi.innovatracker.service.TdCategoriaSementeService;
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
import java.util.List;

@RestController
@RequestMapping("/api/categorias-semente")
@RequiredArgsConstructor
@Tag(name = "1. Categorias de Semente (td_categoria_semente)", description = "CRUD da tabela de domínio de categorias taxonômicas de sementes")
public class TdCategoriaSementeController {

    private final TdCategoriaSementeService service;

    @Operation(summary = "Listar categorias de semente paginadas")
    @GetMapping
    public ResponseEntity<Page<CategoriaSementeResponseDTO>> listar(
            @ParameterObject @PageableDefault(size = 20, sort = "nmeCategoriaSemente", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar todas as categorias de semente (sem paginação)")
    @GetMapping("/todas")
    public ResponseEntity<List<CategoriaSementeResponseDTO>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @Operation(summary = "Buscar categoria de semente por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria encontrada"),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaSementeResponseDTO> buscarPorId(
            @Parameter(description = "ID da categoria de semente", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Buscar categoria de semente por sigla")
    @GetMapping("/sigla/{sigla}")
    public ResponseEntity<CategoriaSementeResponseDTO> buscarPorSigla(
            @Parameter(description = "Sigla da categoria", example = "GRAO")
            @PathVariable String sigla) {
        return ResponseEntity.ok(service.buscarPorSigla(sigla));
    }

    @Operation(summary = "Pesquisar categorias de semente por nome")
    @GetMapping("/pesquisa")
    public ResponseEntity<List<CategoriaSementeResponseDTO>> pesquisarPorNome(
            @RequestParam(defaultValue = "") String nome) {
        return ResponseEntity.ok(service.pesquisarPorNome(nome));
    }

    @Operation(summary = "Criar nova categoria de semente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoria criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "Sigla ou nome duplicado")
    })
    @PostMapping
    public ResponseEntity<CategoriaSementeResponseDTO> criar(
            @Valid @RequestBody CategoriaSementeRequestDTO request) {
        CategoriaSementeResponseDTO criada = service.criar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.idtCategoriaSemente())
                .toUri();

        return ResponseEntity.created(location).body(criada);
    }

    @Operation(summary = "Atualizar categoria de semente existente")
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaSementeResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaSementeRequestDTO request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @Operation(summary = "Excluir categoria de semente")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
