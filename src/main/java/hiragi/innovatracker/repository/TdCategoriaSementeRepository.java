package hiragi.innovatracker.repository;

import hiragi.innovatracker.model.TdCategoriaSemente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TdCategoriaSementeRepository extends JpaRepository<TdCategoriaSemente, Long> {

    Optional<TdCategoriaSemente> findBySglCategoriaSementeIgnoreCase(String sglCategoriaSemente);

    boolean existsBySglCategoriaSementeIgnoreCase(String sglCategoriaSemente);

    Optional<TdCategoriaSemente> findByNmeCategoriaSementeIgnoreCase(String nmeCategoriaSemente);

    boolean existsByNmeCategoriaSementeIgnoreCase(String nmeCategoriaSemente);

    List<TdCategoriaSemente> findByNmeCategoriaSementeContainingIgnoreCaseOrderByNmeCategoriaSementeAsc(String nmeCategoriaSemente);
}
