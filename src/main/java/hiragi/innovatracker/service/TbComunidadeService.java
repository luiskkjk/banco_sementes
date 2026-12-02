package hiragi.innovatracker.service;

import hiragi.innovatracker.dto.ComunidadeRequestDTO;
import hiragi.innovatracker.dto.ComunidadeResponseDTO;
import hiragi.innovatracker.exception.BusinessException;
import hiragi.innovatracker.exception.ResourceNotFoundException;
import hiragi.innovatracker.model.TbComunidade;
import hiragi.innovatracker.repository.TaGuardiaoComunidadeRepository;
import hiragi.innovatracker.repository.TbComunidadeRepository;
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

    /** Filtros opcionais: só os informados entram no WHERE. */
    @Transactional(readOnly = true)
    public Page<ComunidadeResponseDTO> listar(String nome, String uf, Pageable pageable) {
        Specification<TbComunidade> filtros = (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (nome != null && !nome.isBlank()) {
                condicoes.add(cb.like(cb.lower(root.get("nmeComunidade")),
                        "%" + nome.trim().toLowerCase() + "%"));
            }
            if (uf != null && !uf.isBlank()) {
                condicoes.add(cb.equal(root.get("sglUfComunidade"), uf.trim().toUpperCase()));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
        return repository.findAll(filtros, pageable).map(ComunidadeResponseDTO::from);
    }

    @Transactional(readOnly = true)
    public ComunidadeResponseDTO buscarPorId(Long id) {
        return ComunidadeResponseDTO.from(obterEntidade(id));
    }

    @Transactional
    public ComunidadeResponseDTO criar(ComunidadeRequestDTO request) {
        String nome = normalizar(request.nmeComunidade());

        if (repository.existsByNmeComunidadeIgnoreCase(nome)) {
            throw new BusinessException("Já existe uma comunidade com o nome: " + nome);
        }

        TbComunidade comunidade = TbComunidade.builder().build();
        aplicar(comunidade, request, nome);

        TbComunidade salva = repository.save(comunidade);
        log.info("Comunidade criada: idt={}, nome={}", salva.getIdtComunidade(), nome);
        return ComunidadeResponseDTO.from(salva);
    }

    @Transactional
    public ComunidadeResponseDTO atualizar(Long id, ComunidadeRequestDTO request) {
        TbComunidade comunidade = obterEntidade(id);
        String nome = normalizar(request.nmeComunidade());

        repository.findByNmeComunidadeIgnoreCase(nome)
                .filter(existente -> !existente.getIdtComunidade().equals(id))
                .ifPresent(existente -> {
                    throw new BusinessException("Já existe uma comunidade com o nome: " + nome);
                });

        aplicar(comunidade, request, nome);
        log.info("Comunidade atualizada: idt={}", id);
        return ComunidadeResponseDTO.from(repository.save(comunidade));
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

    private void aplicar(TbComunidade comunidade, ComunidadeRequestDTO request, String nome) {
        comunidade.setNmeComunidade(nome);
        comunidade.setNmeMunicipioComunidade(normalizar(request.nmeMunicipioComunidade()));
        comunidade.setSglUfComunidade(normalizar(request.sglUfComunidade()).toUpperCase());
        comunidade.setDscBiomaComunidade(normalizar(request.dscBiomaComunidade()));
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
