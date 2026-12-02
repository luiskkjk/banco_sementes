package hiragi.innovatracker.repository;

import hiragi.innovatracker.model.TbGuardiao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TbGuardiaoRepository
        extends JpaRepository<TbGuardiao, Long>, JpaSpecificationExecutor<TbGuardiao> {

    Optional<TbGuardiao> findByCpfGuardiao(String cpfGuardiao);

    boolean existsByCpfGuardiao(String cpfGuardiao);

    Optional<TbGuardiao> findByEmlGuardiaoIgnoreCase(String emlGuardiao);

    boolean existsByEmlGuardiaoIgnoreCase(String emlGuardiao);
}
