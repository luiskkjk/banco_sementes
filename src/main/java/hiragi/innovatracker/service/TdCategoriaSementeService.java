package hiragi.innovatracker.service;

import hiragi.innovatracker.dto.CategoriaSementeRequestDTO;
import hiragi.innovatracker.dto.CategoriaSementeResponseDTO;
import hiragi.innovatracker.exception.BusinessException;
import hiragi.innovatracker.exception.ResourceNotFoundException;
import hiragi.innovatracker.model.TdCategoriaSemente;
import hiragi.innovatracker.repository.TdCategoriaSementeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TdCategoriaSementeService {

    private final TdCategoriaSementeRepository repository;

    @Transactional(readOnly = true)
    public Page<CategoriaSementeResponseDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(CategoriaSementeResponseDTO::from);
    }

    @Transactional(readOnly = true)
    public List<CategoriaSementeResponseDTO> listarTodas() {
        return repository.findByNmeCategoriaSementeContainingIgnoreCaseOrderByNmeCategoriaSementeAsc("")
                .stream()
                .map(CategoriaSementeResponseDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaSementeResponseDTO buscarPorId(Long id) {
        return CategoriaSementeResponseDTO.from(obterEntidade(id));
    }

    @Transactional(readOnly = true)
    public CategoriaSementeResponseDTO buscarPorSigla(String sigla) {
        String valor = normalizarSigla(sigla);
        return repository.findBySglCategoriaSementeIgnoreCase(valor)
                .map(CategoriaSementeResponseDTO::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria de semente não encontrada para a sigla: " + valor));
    }

    @Transactional(readOnly = true)
    public List<CategoriaSementeResponseDTO> pesquisarPorNome(String nome) {
        return repository.findByNmeCategoriaSementeContainingIgnoreCaseOrderByNmeCategoriaSementeAsc(normalizar(nome))
                .stream()
                .map(CategoriaSementeResponseDTO::from)
                .toList();
    }

    @Transactional
    public CategoriaSementeResponseDTO criar(CategoriaSementeRequestDTO request) {
        String sigla = normalizarSigla(request.sglCategoriaSemente());
        String nome = normalizar(request.nmeCategoriaSemente());

        if (repository.existsBySglCategoriaSementeIgnoreCase(sigla)) {
            throw new BusinessException("Já existe uma categoria de semente com a sigla: " + sigla);
        }
        if (repository.existsByNmeCategoriaSementeIgnoreCase(nome)) {
            throw new BusinessException("Já existe uma categoria de semente com o nome: " + nome);
        }

        TdCategoriaSemente categoria = TdCategoriaSemente.builder()
                .sglCategoriaSemente(sigla)
                .nmeCategoriaSemente(nome)
                .dscCategoriaSemente(normalizar(request.dscCategoriaSemente()))
                .build();

        TdCategoriaSemente salva = repository.save(categoria);
        log.info("Categoria de semente criada: idt={}, sigla={}", salva.getIdtCategoriaSemente(), sigla);

        return CategoriaSementeResponseDTO.from(salva);
    }

    @Transactional
    public CategoriaSementeResponseDTO atualizar(Long id, CategoriaSementeRequestDTO request) {
        TdCategoriaSemente categoria = obterEntidade(id);

        String sigla = normalizarSigla(request.sglCategoriaSemente());
        String nome = normalizar(request.nmeCategoriaSemente());

        validarSiglaDuplicada(sigla, id);
        validarNomeDuplicado(nome, id);

        categoria.setSglCategoriaSemente(sigla);
        categoria.setNmeCategoriaSemente(nome);
        categoria.setDscCategoriaSemente(normalizar(request.dscCategoriaSemente()));

        log.info("Categoria de semente atualizada: idt={}", id);
        return CategoriaSementeResponseDTO.from(repository.save(categoria));
    }

    @Transactional
    public void excluir(Long id) {
        TdCategoriaSemente categoria = obterEntidade(id);

        try {
            repository.delete(categoria);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            log.warn("Falha ao excluir categoria de semente idt={}: {}", id, e.getMostSpecificCause().getMessage());
            throw new BusinessException(
                    "Não é possível excluir a categoria de semente: existem variedades vinculadas a ela.");
        }

        log.info("Categoria de semente excluída: idt={}", id);
    }

    public TdCategoriaSemente obterEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria de semente não encontrada para o id: " + id));
    }

    private void validarSiglaDuplicada(String sigla, Long idAtual) {
        repository.findBySglCategoriaSementeIgnoreCase(sigla)
                .filter(existente -> !existente.getIdtCategoriaSemente().equals(idAtual))
                .ifPresent(existente -> {
                    throw new BusinessException("Já existe uma categoria de semente com a sigla: " + sigla);
                });
    }

    private void validarNomeDuplicado(String nome, Long idAtual) {
        repository.findByNmeCategoriaSementeIgnoreCase(nome)
                .filter(existente -> !existente.getIdtCategoriaSemente().equals(idAtual))
                .ifPresent(existente -> {
                    throw new BusinessException("Já existe uma categoria de semente com o nome: " + nome);
                });
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String normalizarSigla(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }
}
