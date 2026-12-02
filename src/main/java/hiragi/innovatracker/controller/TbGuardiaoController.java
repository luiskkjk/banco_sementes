package hiragi.innovatracker.controller;

import hiragi.innovatracker.dto.GuardiaoRequestDTO;
import hiragi.innovatracker.dto.GuardiaoResponseDTO;
import hiragi.innovatracker.service.TbGuardiaoService;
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
@RequestMapping("/api/guardioes")
@RequiredArgsConstructor
@Tag(name = "5. Guardiões (tb_guardiao)", description = "CRUD da tabela forte de guardiões/agricultores")
public class TbGuardiaoController {

    private final TbGuardiaoService service;

    @Operation(summary = "Listar guardiões paginados, com filtros opcionais por nome e situação")
    @GetMapping
    public ResponseEntity<Page<GuardiaoResponseDTO>> listar(
            @Parameter(description = "Trecho do nome", example = "maria") @RequestParam(required = false) String nome,
            @Parameter(description = "Somente ativos (true) ou inativos (false)") @RequestParam(required = false) Boolean ativo,
            @ParameterObject @PageableDefault(size = 20, sort = "nmeGuardiao", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return ResponseEntity.ok(service.listar(nome, ativo, pageable));
    }

    @Operation(summary = "Buscar guardião por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guardião encontrado"),
            @ApiResponse(responseCode = "404", description = "Guardião não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<GuardiaoResponseDTO> buscarPorId(
            @Parameter(description = "ID do guardião", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Criar novo guardião")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Guardião criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (inclusive CPF)"),
            @ApiResponse(responseCode = "409", description = "CPF ou e-mail duplicado")
    })
    @PostMapping
    public ResponseEntity<GuardiaoResponseDTO> criar(@Valid @RequestBody GuardiaoRequestDTO request) {
        GuardiaoResponseDTO criado = service.criar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.idtGuardiao())
                .toUri();

        return ResponseEntity.created(location).body(criado);
    }

    @Operation(summary = "Atualizar guardião existente",
            description = "Ao inativar o guardião (flgAtivoGuardiao=false), os vínculos ativos dele com comunidades também são inativados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guardião atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Guardião não encontrado"),
            @ApiResponse(responseCode = "409", description = "CPF ou e-mail duplicado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<GuardiaoResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody GuardiaoRequestDTO request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @Operation(summary = "Excluir guardião")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Guardião excluído"),
            @ApiResponse(responseCode = "404", description = "Guardião não encontrado"),
            @ApiResponse(responseCode = "409", description = "Guardião possui vínculos com comunidades")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
