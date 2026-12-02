package hiragi.innovatracker.repository;

import hiragi.innovatracker.model.TbComunidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TbComunidadeRepository extends JpaRepository<TbComunidade, Long> {
    Optional<TbComunidade> findByNmeComunidadeIgnoreCase(String nmeComunidade);
}
