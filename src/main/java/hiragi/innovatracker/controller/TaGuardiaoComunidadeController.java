package hiragi.innovatracker.controller;

import hiragi.innovatracker.dto.GuardiaoComunidadeRequestDTO;
import hiragi.innovatracker.dto.GuardiaoComunidadeResponseDTO;
import hiragi.innovatracker.service.TaGuardiaoComunidadeService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/guardioes-comunidades")
@RequiredArgsConstructor
@Tag(name = "3. Vínculos Guardião-Comunidade (ta_guardiao_comunidade)", description = "CRUD da tabela associativa entre guardiões e comunidades rurais")
public class TaGuardiaoComunidadeController {

    private final TaGuardiaoComunidadeService service;

    @Operation(summary = "Listar vínculos guardião-comunidade paginados")
    @GetMapping
    public ResponseEntity<Page<GuardiaoComunidadeResponseDTO>> listar(
            @ParameterObject @PageableDefault(size = 20, sort = "dtaVinculoComunidade", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Buscar vínculo por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vínculo encontrado"),
            @ApiResponse(responseCode = "404", description = "Vínculo não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<GuardiaoComunidadeResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Listar comunidades vinculadas a um guardião")
    @GetMapping("/guardiao/{codGuardiao}")
    public ResponseEntity<List<GuardiaoComunidadeResponseDTO>> listarPorGuardiao(@PathVariable Long codGuardiao) {
        return ResponseEntity.ok(service.listarPorGuardiao(codGuardiao));
    }

    @Operation(summary = "Listar guardiões vinculados a uma comunidade")
    @GetMapping("/comunidade/{codComunidade}")
    public ResponseEntity<List<GuardiaoComunidadeResponseDTO>> listarPorComunidade(@PathVariable Long codComunidade) {
        return ResponseEntity.ok(service.listarPorComunidade(codComunidade));
    }

    @Operation(summary = "Vincular um guardião a uma comunidade rural")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vínculo criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Guardião ou comunidade não encontrados"),
            @ApiResponse(responseCode = "409", description = "Vínculo já existente ou guardião inativo")
    })
    @PostMapping
    public ResponseEntity<GuardiaoComunidadeResponseDTO> criar(
            @Valid @RequestBody GuardiaoComunidadeRequestDTO request) {
        GuardiaoComunidadeResponseDTO criado = service.criar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.idtGuardiaoComunidade())
                .toUri();

        return ResponseEntity.created(location).body(criado);
    }

    @Operation(summary = "Atualizar vínculo guardião-comunidade existente")
    @PutMapping("/{id}")
    public ResponseEntity<GuardiaoComunidadeResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody GuardiaoComunidadeRequestDTO request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @Operation(summary = "Excluir vínculo guardião-comunidade")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
