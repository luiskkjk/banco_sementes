package hiragi.innovatracker.repository;

import hiragi.innovatracker.model.TbComunidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TbComunidadeRepository
        extends JpaRepository<TbComunidade, Long>, JpaSpecificationExecutor<TbComunidade> {

    Optional<TbComunidade> findByNmeComunidadeIgnoreCase(String nmeComunidade);

    boolean existsByNmeComunidadeIgnoreCase(String nmeComunidade);
}
