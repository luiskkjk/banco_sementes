package hiragi.innovatracker.repository;

import hiragi.innovatracker.model.TbGuardiao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TbGuardiaoRepository extends JpaRepository<TbGuardiao, Long> {
    Optional<TbGuardiao> findByCpfGuardiao(String cpfGuardiao);
    boolean existsByCpfGuardiao(String cpfGuardiao);
}
