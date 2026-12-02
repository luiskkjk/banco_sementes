package hiragi.innovatracker.service;

import hiragi.innovatracker.dto.CategoriaSementeRequestDTO;
import hiragi.innovatracker.dto.CategoriaSementeResponseDTO;
import hiragi.innovatracker.exception.BusinessException;
import hiragi.innovatracker.exception.ResourceNotFoundException;
import hiragi.innovatracker.mapper.CategoriaSementeMapper;
import hiragi.innovatracker.model.TdCategoriaSemente;
import hiragi.innovatracker.repository.TbVariedadeSementeRepository;
import hiragi.innovatracker.repository.TdCategoriaSementeRepository;
import hiragi.innovatracker.util.Texto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    private final TbVariedadeSementeRepository variedadeRepository;
    private final CategoriaSementeMapper mapper;

    @Transactional(readOnly = true)
    public Page<CategoriaSementeResponseDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::paraResposta);
    }

    @Transactional(readOnly = true)
    public List<CategoriaSementeResponseDTO> listarTodas() {
        return repository.findByNmeCategoriaSementeContainingIgnoreCaseOrderByNmeCategoriaSementeAsc("")
                .stream()
                .map(mapper::paraResposta)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaSementeResponseDTO buscarPorId(Long id) {
        return mapper.paraResposta(obterEntidade(id));
    }

    @Transactional(readOnly = true)
    public CategoriaSementeResponseDTO buscarPorSigla(String sigla) {
        String valor = Texto.maiusculas(sigla);
        return repository.findBySglCategoriaSementeIgnoreCase(valor)
                .map(mapper::paraResposta)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria de semente não encontrada para a sigla: " + valor));
    }

    @Transactional(readOnly = true)
    public List<CategoriaSementeResponseDTO> pesquisarPorNome(String nome) {
        return repository.findByNmeCategoriaSementeContainingIgnoreCaseOrderByNmeCategoriaSementeAsc(Texto.limpar(nome))
                .stream()
                .map(mapper::paraResposta)
                .toList();
    }

    @Transactional
    public CategoriaSementeResponseDTO criar(CategoriaSementeRequestDTO request) {
        String sigla = Texto.maiusculas(request.sglCategoriaSemente());
        String nome = Texto.limpar(request.nmeCategoriaSemente());

        if (repository.existsBySglCategoriaSementeIgnoreCase(sigla)) {
            throw new BusinessException("Já existe uma categoria de semente com a sigla: " + sigla);
        }
        if (repository.existsByNmeCategoriaSementeIgnoreCase(nome)) {
            throw new BusinessException("Já existe uma categoria de semente com o nome: " + nome);
        }

        TdCategoriaSemente salva = repository.save(mapper.paraEntidade(request));
        log.info("Categoria de semente criada: idt={}, sigla={}", salva.getIdtCategoriaSemente(), sigla);
        return mapper.paraResposta(salva);
    }

    @Transactional
    public CategoriaSementeResponseDTO atualizar(Long id, CategoriaSementeRequestDTO request) {
        TdCategoriaSemente categoria = obterEntidade(id);

        validarSiglaDuplicada(Texto.maiusculas(request.sglCategoriaSemente()), id);
        validarNomeDuplicado(Texto.limpar(request.nmeCategoriaSemente()), id);

        mapper.atualizar(categoria, request);

        log.info("Categoria de semente atualizada: idt={}", id);
        return mapper.paraResposta(repository.save(categoria));
    }

    @Transactional
    public void excluir(Long id) {
        TdCategoriaSemente categoria = obterEntidade(id);

        if (variedadeRepository.existsByTdCategoriaSemente_IdtCategoriaSemente(id)) {
            throw new BusinessException(
                    "Não é possível excluir a categoria de semente: existem variedades vinculadas a ela.");
        }

        repository.delete(categoria);
        repository.flush();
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
}
