package hiragi.innovatracker.service;

import hiragi.innovatracker.dto.ComunidadeRequestDTO;
import hiragi.innovatracker.dto.ComunidadeResponseDTO;
import hiragi.innovatracker.exception.BusinessException;
import hiragi.innovatracker.exception.ResourceNotFoundException;
import hiragi.innovatracker.mapper.ComunidadeMapper;
import hiragi.innovatracker.model.TbComunidade;
import hiragi.innovatracker.repository.TaGuardiaoComunidadeRepository;
import hiragi.innovatracker.repository.TbComunidadeRepository;
import hiragi.innovatracker.util.Texto;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TbComunidadeService {

    private final TbComunidadeRepository repository;
    private final TaGuardiaoComunidadeRepository vinculoRepository;
    private final ComunidadeMapper mapper;

    /** Filtros opcionais: só os informados entram no WHERE. */
    @Transactional(readOnly = true)
    public Page<ComunidadeResponseDTO> listar(String nome, String uf, Pageable pageable) {
        Specification<TbComunidade> filtros = (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (Texto.preenchido(nome)) {
                condicoes.add(cb.like(cb.lower(root.get("nmeComunidade")), Texto.contem(nome)));
            }
            if (Texto.preenchido(uf)) {
                condicoes.add(cb.equal(root.get("sglUfComunidade"), Texto.maiusculas(uf)));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
        return repository.findAll(filtros, pageable).map(mapper::paraResposta);
    }

    @Transactional(readOnly = true)
    public ComunidadeResponseDTO buscarPorId(Long id) {
        return mapper.paraResposta(obterEntidade(id));
    }

    @Transactional
    public ComunidadeResponseDTO criar(ComunidadeRequestDTO request) {
        String nome = Texto.limpar(request.nmeComunidade());

        if (repository.existsByNmeComunidadeIgnoreCase(nome)) {
            throw new BusinessException("Já existe uma comunidade com o nome: " + nome);
        }

        TbComunidade salva = repository.save(mapper.paraEntidade(request));
        log.info("Comunidade criada: idt={}, nome={}", salva.getIdtComunidade(), nome);
        return mapper.paraResposta(salva);
    }

    @Transactional
    public ComunidadeResponseDTO atualizar(Long id, ComunidadeRequestDTO request) {
        TbComunidade comunidade = obterEntidade(id);
        String nome = Texto.limpar(request.nmeComunidade());

        repository.findByNmeComunidadeIgnoreCase(nome)
                .filter(existente -> !existente.getIdtComunidade().equals(id))
                .ifPresent(existente -> {
                    throw new BusinessException("Já existe uma comunidade com o nome: " + nome);
                });

        mapper.atualizar(comunidade, request);
        log.info("Comunidade atualizada: idt={}", id);
        return mapper.paraResposta(repository.save(comunidade));
    }

    @Transactional
    public void excluir(Long id) {
        TbComunidade comunidade = obterEntidade(id);

        if (vinculoRepository.existsByTbComunidade_IdtComunidade(id)) {
            throw new BusinessException(
                    "Não é possível excluir a comunidade: existem guardiões vinculados a ela. Exclua os vínculos antes.");
        }

        repository.delete(comunidade);
        repository.flush();
        log.info("Comunidade excluída: idt={}", id);
    }

    public TbComunidade obterEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comunidade não encontrada para o id: " + id));
    }
}
