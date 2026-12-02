package hiragi.innovatracker.service;

import hiragi.innovatracker.dto.VariedadeSementeRequestDTO;
import hiragi.innovatracker.dto.VariedadeSementeResponseDTO;
import hiragi.innovatracker.exception.ResourceNotFoundException;
import hiragi.innovatracker.exception.BusinessException;
import hiragi.innovatracker.mapper.VariedadeSementeMapper;
import hiragi.innovatracker.model.TbVariedadeSemente;
import hiragi.innovatracker.model.TdCategoriaSemente;
import hiragi.innovatracker.repository.TbVariedadeSementeRepository;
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
public class TbVariedadeSementeService {

    private final TbVariedadeSementeRepository repository;
    private final TdCategoriaSementeService categoriaSementeService;
    private final VariedadeSementeMapper mapper;

    @Transactional(readOnly = true)
    public Page<VariedadeSementeResponseDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::paraResposta);
    }

    /**
     * Busca dinâmica: só os filtros informados entram no WHERE. Nome busca no nome popular
     * e no científico; solo e clima buscam nas respectivas adaptabilidades.
     */
    @Transactional(readOnly = true)
    public Page<VariedadeSementeResponseDTO> pesquisar(String nome, String solo, String clima,
                                                       Long codCategoria, Boolean ativa, Pageable pageable) {
        Specification<TbVariedadeSemente> filtros = (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (Texto.preenchido(nome)) {
                condicoes.add(cb.or(
                        cb.like(cb.lower(root.get("nmePopularVariedadeSemente")), Texto.contem(nome)),
                        cb.like(cb.lower(root.get("nmeCientificoVariedadeSemente")), Texto.contem(nome))));
            }
            if (Texto.preenchido(solo)) {
                condicoes.add(cb.like(cb.lower(root.get("dscAdaptabilidadeSolo")), Texto.contem(solo)));
            }
            if (Texto.preenchido(clima)) {
                condicoes.add(cb.like(cb.lower(root.get("dscAdaptabilidadeClima")), Texto.contem(clima)));
            }
            if (codCategoria != null) {
                condicoes.add(cb.equal(root.get("tdCategoriaSemente").get("idtCategoriaSemente"), codCategoria));
            }
            if (ativa != null) {
                condicoes.add(cb.equal(root.get("flgAtivaVariedadeSemente"), ativa));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
        return repository.findAll(filtros, pageable).map(mapper::paraResposta);
    }

    @Transactional(readOnly = true)
    public VariedadeSementeResponseDTO buscarPorId(Long id) {
        return mapper.paraResposta(obterEntidade(id));
    }

    @Transactional
    public VariedadeSementeResponseDTO criar(VariedadeSementeRequestDTO request) {
        String nomePopular = Texto.limpar(request.nmePopularVariedadeSemente());

        if (repository.existsByNmePopularVariedadeSementeIgnoreCase(nomePopular)) {
            throw new BusinessException("Já existe uma variedade de semente cadastrada com o nome popular: " + nomePopular);
        }

        TdCategoriaSemente categoria = categoriaSementeService.obterEntidade(request.codCategoriaSemente());

        TbVariedadeSemente salva = repository.save(mapper.paraEntidade(request, categoria));
        log.info("Variedade de semente criada: idt={}, nomePopular={}", salva.getIdtVariedadeSemente(), nomePopular);
        return mapper.paraResposta(salva);
    }

    @Transactional
    public VariedadeSementeResponseDTO atualizar(Long id, VariedadeSementeRequestDTO request) {
        TbVariedadeSemente variedade = obterEntidade(id);
        String nomePopular = Texto.limpar(request.nmePopularVariedadeSemente());

        repository.findByNmePopularVariedadeSementeIgnoreCase(nomePopular)
                .filter(existente -> !existente.getIdtVariedadeSemente().equals(id))
                .ifPresent(existente -> {
                    throw new BusinessException("Já existe outra variedade de semente com o nome popular: " + nomePopular);
                });

        TdCategoriaSemente categoria = categoriaSementeService.obterEntidade(request.codCategoriaSemente());

        mapper.atualizar(variedade, request, categoria);
        if (request.flgAtivaVariedadeSemente() != null) {
            variedade.setFlgAtivaVariedadeSemente(request.flgAtivaVariedadeSemente());
        }

        log.info("Variedade de semente atualizada: idt={}", id);
        return mapper.paraResposta(repository.save(variedade));
    }

    @Transactional
    public void excluir(Long id) {
        TbVariedadeSemente variedade = obterEntidade(id);
        repository.delete(variedade);
        repository.flush(); // se houver registro dependente, o erro de integridade aparece aqui (409)
        log.info("Variedade de semente excluída: idt={}", id);
    }

    public TbVariedadeSemente obterEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Variedade de semente não encontrada para o id: " + id));
    }
}
