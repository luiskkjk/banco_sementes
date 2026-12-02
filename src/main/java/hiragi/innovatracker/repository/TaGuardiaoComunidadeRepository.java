package hiragi.innovatracker.repository;

import hiragi.innovatracker.model.TaGuardiaoComunidade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaGuardiaoComunidadeRepository extends JpaRepository<TaGuardiaoComunidade, Long> {

    boolean existsByTbGuardiao_IdtGuardiaoAndTbComunidade_IdtComunidade(Long codGuardiao, Long codComunidade);

    Optional<TaGuardiaoComunidade> findByTbGuardiao_IdtGuardiaoAndTbComunidade_IdtComunidade(Long codGuardiao, Long codComunidade);

    List<TaGuardiaoComunidade> findByTbGuardiao_IdtGuardiaoOrderByDtaVinculoComunidadeDesc(Long codGuardiao);

    List<TaGuardiaoComunidade> findByTbComunidade_IdtComunidadeOrderByTbGuardiao_NmeGuardiaoAsc(Long codComunidade);

    Page<TaGuardiaoComunidade> findAll(Pageable pageable);

    boolean existsByTbGuardiao_IdtGuardiao(Long codGuardiao);

    boolean existsByTbComunidade_IdtComunidade(Long codComunidade);
}
