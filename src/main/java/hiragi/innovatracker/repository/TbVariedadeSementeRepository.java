package hiragi.innovatracker.repository;

import hiragi.innovatracker.model.TbVariedadeSemente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TbVariedadeSementeRepository
        extends JpaRepository<TbVariedadeSemente, Long>, JpaSpecificationExecutor<TbVariedadeSemente> {

    Optional<TbVariedadeSemente> findByNmePopularVariedadeSementeIgnoreCase(String nmePopular);

    boolean existsByNmePopularVariedadeSementeIgnoreCase(String nmePopular);

    boolean existsByTdCategoriaSemente_IdtCategoriaSemente(Long codCategoria);
}
