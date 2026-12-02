package hiragi.innovatracker.service;

import hiragi.innovatracker.dto.GuardiaoComunidadeRequestDTO;
import hiragi.innovatracker.dto.GuardiaoComunidadeResponseDTO;
import hiragi.innovatracker.exception.BusinessException;
import hiragi.innovatracker.exception.ResourceNotFoundException;
import hiragi.innovatracker.mapper.GuardiaoComunidadeMapper;
import hiragi.innovatracker.model.TaGuardiaoComunidade;
import hiragi.innovatracker.model.TbComunidade;
import hiragi.innovatracker.model.TbGuardiao;
import hiragi.innovatracker.repository.TaGuardiaoComunidadeRepository;
import hiragi.innovatracker.repository.TbComunidadeRepository;
import hiragi.innovatracker.repository.TbGuardiaoRepository;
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
public class TaGuardiaoComunidadeService {

    private final TaGuardiaoComunidadeRepository repository;
    private final TbGuardiaoRepository guardiaoRepository;
    private final TbComunidadeRepository comunidadeRepository;
    private final GuardiaoComunidadeMapper mapper;

    @Transactional(readOnly = true)
    public Page<GuardiaoComunidadeResponseDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::paraResposta);
    }

    @Transactional(readOnly = true)
    public GuardiaoComunidadeResponseDTO buscarPorId(Long id) {
        return mapper.paraResposta(obterEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<GuardiaoComunidadeResponseDTO> listarPorGuardiao(Long codGuardiao) {
        if (!guardiaoRepository.existsById(codGuardiao)) {
            throw new ResourceNotFoundException("Guardião não encontrado para o id: " + codGuardiao);
        }
        return repository.findByTbGuardiao_IdtGuardiaoOrderByDtaVinculoComunidadeDesc(codGuardiao)
                .stream()
                .map(mapper::paraResposta)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GuardiaoComunidadeResponseDTO> listarPorComunidade(Long codComunidade) {
        if (!comunidadeRepository.existsById(codComunidade)) {
            throw new ResourceNotFoundException("Comunidade não encontrada para o id: " + codComunidade);
        }
        return repository.findByTbComunidade_IdtComunidadeOrderByTbGuardiao_NmeGuardiaoAsc(codComunidade)
                .stream()
                .map(mapper::paraResposta)
                .toList();
    }

    @Transactional
    public GuardiaoComunidadeResponseDTO criar(GuardiaoComunidadeRequestDTO request) {
        TbGuardiao guardiao = obterGuardiao(request.codGuardiao());
        TbComunidade comunidade = obterComunidade(request.codComunidade());

        if (Boolean.FALSE.equals(guardiao.getFlgAtivoGuardiao())) {
            throw new BusinessException("Não é possível vincular um guardião inativo a uma comunidade.");
        }

        if (repository.existsByTbGuardiao_IdtGuardiaoAndTbComunidade_IdtComunidade(
                request.codGuardiao(), request.codComunidade())) {
            throw new BusinessException(
                    "O guardião '%s' já está vinculado à comunidade '%s'."
                            .formatted(guardiao.getNmeGuardiao(), comunidade.getNmeComunidade()));
        }

        TaGuardiaoComunidade salvo = repository.save(mapper.paraEntidade(request, guardiao, comunidade));
        log.info("Vínculo guardião-comunidade criado: idt={}, guardiao={}, comunidade={}",
                salvo.getIdtGuardiaoComunidade(), guardiao.getIdtGuardiao(), comunidade.getIdtComunidade());

        return mapper.paraResposta(salvo);
    }

    @Transactional
    public GuardiaoComunidadeResponseDTO atualizar(Long id, GuardiaoComunidadeRequestDTO request) {
        TaGuardiaoComunidade vinculo = obterEntidade(id);
        TbGuardiao guardiao = obterGuardiao(request.codGuardiao());
        TbComunidade comunidade = obterComunidade(request.codComunidade());

        repository.findByTbGuardiao_IdtGuardiaoAndTbComunidade_IdtComunidade(
                        request.codGuardiao(), request.codComunidade())
                .filter(existente -> !existente.getIdtGuardiaoComunidade().equals(id))
                .ifPresent(existente -> {
                    throw new BusinessException(
                            "Já existe outro vínculo entre o guardião '%s' e a comunidade '%s'."
                                    .formatted(guardiao.getNmeGuardiao(), comunidade.getNmeComunidade()));
                });

        mapper.atualizar(vinculo, request, guardiao, comunidade);
        if (request.flgAtivoVinculo() != null) {
            vinculo.setFlgAtivoVinculo(request.flgAtivoVinculo());
        }
        // um guardião inativo não pode ter vínculo ativo (inativá-lo já inativa os vínculos dele)
        if (Boolean.TRUE.equals(vinculo.getFlgAtivoVinculo()) && Boolean.FALSE.equals(guardiao.getFlgAtivoGuardiao())) {
            throw new BusinessException("Não é possível manter ativo o vínculo de um guardião inativo.");
        }

        log.info("Vínculo guardião-comunidade atualizado: idt={}", id);
        return mapper.paraResposta(repository.save(vinculo));
    }

    @Transactional
    public void excluir(Long id) {
        TaGuardiaoComunidade vinculo = obterEntidade(id);
        repository.delete(vinculo);
        log.info("Vínculo guardião-comunidade excluído: idt={}", id);
    }

    private TaGuardiaoComunidade obterEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vínculo guardião-comunidade não encontrado para o id: " + id));
    }

    private TbGuardiao obterGuardiao(Long id) {
        return guardiaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Guardião não encontrado para o id: " + id));
    }

    private TbComunidade obterComunidade(Long id) {
        return comunidadeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Comunidade não encontrada para o id: " + id));
    }

}
