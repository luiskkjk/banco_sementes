package hiragi.innovatracker.service;

import hiragi.innovatracker.dto.GuardiaoRequestDTO;
import hiragi.innovatracker.dto.GuardiaoResponseDTO;
import hiragi.innovatracker.exception.BusinessException;
import hiragi.innovatracker.exception.ResourceNotFoundException;
import hiragi.innovatracker.mapper.GuardiaoMapper;
import hiragi.innovatracker.model.TaGuardiaoComunidade;
import hiragi.innovatracker.model.TbGuardiao;
import hiragi.innovatracker.repository.TaGuardiaoComunidadeRepository;
import hiragi.innovatracker.repository.TbGuardiaoRepository;
import hiragi.innovatracker.util.Texto;
import hiragi.innovatracker.validation.CpfValidator;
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
public class TbGuardiaoService {

    private final TbGuardiaoRepository repository;
    private final TaGuardiaoComunidadeRepository vinculoRepository;
    private final GuardiaoMapper mapper;

    /** Filtros opcionais: só os informados entram no WHERE. */
    @Transactional(readOnly = true)
    public Page<GuardiaoResponseDTO> listar(String nome, Boolean ativo, Pageable pageable) {
        Specification<TbGuardiao> filtros = (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (Texto.preenchido(nome)) {
                condicoes.add(cb.like(cb.lower(root.get("nmeGuardiao")), Texto.contem(nome)));
            }
            if (ativo != null) {
                condicoes.add(cb.equal(root.get("flgAtivoGuardiao"), ativo));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
        return repository.findAll(filtros, pageable).map(mapper::paraResposta);
    }

    @Transactional(readOnly = true)
    public GuardiaoResponseDTO buscarPorId(Long id) {
        return mapper.paraResposta(obterEntidade(id));
    }

    @Transactional
    public GuardiaoResponseDTO criar(GuardiaoRequestDTO request) {
        String cpf = CpfValidator.somenteDigitos(request.cpfGuardiao());
        String email = Texto.email(request.emlGuardiao());

        if (repository.existsByCpfGuardiao(cpf)) {
            throw new BusinessException("Já existe um guardião com este CPF.");
        }
        if (repository.existsByEmlGuardiaoIgnoreCase(email)) {
            throw new BusinessException("Já existe um guardião com o e-mail: " + email);
        }

        TbGuardiao salvo = repository.save(mapper.paraEntidade(request));
        log.info("Guardião criado: idt={}", salvo.getIdtGuardiao());
        return mapper.paraResposta(salvo);
    }

    @Transactional
    public GuardiaoResponseDTO atualizar(Long id, GuardiaoRequestDTO request) {
        TbGuardiao guardiao = obterEntidade(id);
        String cpf = CpfValidator.somenteDigitos(request.cpfGuardiao());
        String email = Texto.email(request.emlGuardiao());

        repository.findByCpfGuardiao(cpf)
                .filter(existente -> !existente.getIdtGuardiao().equals(id))
                .ifPresent(existente -> {
                    throw new BusinessException("Já existe um guardião com este CPF.");
                });
        repository.findByEmlGuardiaoIgnoreCase(email)
                .filter(existente -> !existente.getIdtGuardiao().equals(id))
                .ifPresent(existente -> {
                    throw new BusinessException("Já existe um guardião com o e-mail: " + email);
                });

        mapper.atualizar(guardiao, request);

        // Regra: ao inativar o guardião, os vínculos ativos dele também são inativados,
        // na mesma transação (ou muda tudo, ou não muda nada).
        if (request.flgAtivoGuardiao() != null) {
            boolean estavaAtivo = Boolean.TRUE.equals(guardiao.getFlgAtivoGuardiao());
            guardiao.setFlgAtivoGuardiao(request.flgAtivoGuardiao());
            if (estavaAtivo && !request.flgAtivoGuardiao()) {
                inativarVinculos(id);
            }
        }

        log.info("Guardião atualizado: idt={}", id);
        return mapper.paraResposta(repository.save(guardiao));
    }

    @Transactional
    public void excluir(Long id) {
        TbGuardiao guardiao = obterEntidade(id);

        if (vinculoRepository.existsByTbGuardiao_IdtGuardiao(id)) {
            throw new BusinessException(
                    "Não é possível excluir o guardião: ele possui vínculos com comunidades. "
                            + "Exclua os vínculos ou inative o guardião.");
        }

        repository.delete(guardiao);
        repository.flush();
        log.info("Guardião excluído: idt={}", id);
    }

    public TbGuardiao obterEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guardião não encontrado para o id: " + id));
    }

    private void inativarVinculos(Long codGuardiao) {
        List<TaGuardiaoComunidade> vinculos =
                vinculoRepository.findByTbGuardiao_IdtGuardiaoOrderByDtaVinculoComunidadeDesc(codGuardiao);
        for (TaGuardiaoComunidade vinculo : vinculos) {
            vinculo.setFlgAtivoVinculo(false);
        }
    }
}
