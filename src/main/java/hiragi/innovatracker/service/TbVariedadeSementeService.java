package hiragi.innovatracker.service;

import hiragi.innovatracker.dto.VariedadeSementeRequestDTO;
import hiragi.innovatracker.dto.VariedadeSementeResponseDTO;
import hiragi.innovatracker.exception.BusinessException;
import hiragi.innovatracker.exception.ResourceNotFoundException;
import hiragi.innovatracker.model.TbVariedadeSemente;
import hiragi.innovatracker.model.TdCategoriaSemente;
import hiragi.innovatracker.repository.TbVariedadeSementeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TbVariedadeSementeService {

    private final TbVariedadeSementeRepository repository;
    private final TdCategoriaSementeService categoriaSementeService;

    @Transactional(readOnly = true)
    public Page<VariedadeSementeResponseDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(VariedadeSementeResponseDTO::from);
    }

    @Transactional(readOnly = true)
    public Page<VariedadeSementeResponseDTO> pesquisar(String nome, String solo, String clima, Long codCategoria, Pageable pageable) {
        return repository.buscarComFiltros(
                normalizarFiltro(nome),
                normalizarFiltro(solo),
                normalizarFiltro(clima),
                codCategoria,
                pageable
        ).map(VariedadeSementeResponseDTO::from);
    }

    @Transactional(readOnly = true)
    public VariedadeSementeResponseDTO buscarPorId(Long id) {
        return VariedadeSementeResponseDTO.from(obterEntidade(id));
    }

    @Transactional
    public VariedadeSementeResponseDTO criar(VariedadeSementeRequestDTO request) {
        String nomePopular = normalizar(request.nmePopularVariedadeSemente());

        if (repository.existsByNmePopularVariedadeSementeIgnoreCase(nomePopular)) {
            throw new BusinessException("Já existe uma variedade de semente cadastrada com o nome popular: " + nomePopular);
        }

        TdCategoriaSemente categoria = categoriaSementeService.obterEntidade(request.codCategoriaSemente());

        TbVariedadeSemente variedade = TbVariedadeSemente.builder()
                .tdCategoriaSemente(categoria)
                .nmePopularVariedadeSemente(nomePopular)
                .nmeCientificoVariedadeSemente(normalizar(request.nmeCientificoVariedadeSemente()))
                .dscAdaptabilidadeSolo(normalizar(request.dscAdaptabilidadeSolo()))
                .dscAdaptabilidadeClima(normalizar(request.dscAdaptabilidadeClima()))
                .qtdCicloDias(request.qtdCicloDias())
                .obsVariedadeSemente(normalizarOpcional(request.obsVariedadeSemente()))
                .flgAtivaVariedadeSemente(request.flgAtivaVariedadeSemente() != null ? request.flgAtivaVariedadeSemente() : true)
                .build();

        TbVariedadeSemente salva = repository.save(variedade);
        log.info("Variedade de semente criada: idt={}, nomePopular={}", salva.getIdtVariedadeSemente(), nomePopular);

        return VariedadeSementeResponseDTO.from(salva);
    }

    @Transactional
    public VariedadeSementeResponseDTO atualizar(Long id, VariedadeSementeRequestDTO request) {
        TbVariedadeSemente variedade = obterEntidade(id);
        String nomePopular = normalizar(request.nmePopularVariedadeSemente());

        repository.findByNmePopularVariedadeSementeIgnoreCase(nomePopular)
                .filter(existente -> !existente.getIdtVariedadeSemente().equals(id))
                .ifPresent(existente -> {
                    throw new BusinessException("Já existe outra variedade de semente com o nome popular: " + nomePopular);
                });

        TdCategoriaSemente categoria = categoriaSementeService.obterEntidade(request.codCategoriaSemente());

        variedade.setTdCategoriaSemente(categoria);
        variedade.setNmePopularVariedadeSemente(nomePopular);
        variedade.setNmeCientificoVariedadeSemente(normalizar(request.nmeCientificoVariedadeSemente()));
        variedade.setDscAdaptabilidadeSolo(normalizar(request.dscAdaptabilidadeSolo()));
        variedade.setDscAdaptabilidadeClima(normalizar(request.dscAdaptabilidadeClima()));
        variedade.setQtdCicloDias(request.qtdCicloDias());
        variedade.setObsVariedadeSemente(normalizarOpcional(request.obsVariedadeSemente()));
        if (request.flgAtivaVariedadeSemente() != null) {
            variedade.setFlgAtivaVariedadeSemente(request.flgAtivaVariedadeSemente());
        }

        log.info("Variedade de semente atualizada: idt={}", id);
        return VariedadeSementeResponseDTO.from(repository.save(variedade));
    }

    @Transactional
    public void excluir(Long id) {
        TbVariedadeSemente variedade = obterEntidade(id);

        try {
            repository.delete(variedade);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            log.warn("Falha ao excluir variedade de semente idt={}: {}", id, e.getMostSpecificCause().getMessage());
            throw new BusinessException(
                    "Não é possível excluir a variedade de semente: existem registros vinculados a ela.");
        }

        log.info("Variedade de semente excluída: idt={}", id);
    }

    public TbVariedadeSemente obterEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Variedade de semente não encontrada para o id: " + id));
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String normalizarOpcional(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private String normalizarFiltro(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
