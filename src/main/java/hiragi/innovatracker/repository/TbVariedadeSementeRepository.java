package hiragi.innovatracker.repository;

import hiragi.innovatracker.model.TbVariedadeSemente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TbVariedadeSementeRepository extends JpaRepository<TbVariedadeSemente, Long> {

    Optional<TbVariedadeSemente> findByNmePopularVariedadeSementeIgnoreCase(String nmePopular);

    boolean existsByNmePopularVariedadeSementeIgnoreCase(String nmePopular);

    @Query("""
           SELECT v FROM TbVariedadeSemente v
           WHERE (:nome IS NULL OR LOWER(v.nmePopularVariedadeSemente) LIKE LOWER(CONCAT('%', :nome, '%'))
                  OR LOWER(v.nmeCientificoVariedadeSemente) LIKE LOWER(CONCAT('%', :nome, '%')))
             AND (:solo IS NULL OR LOWER(v.dscAdaptabilidadeSolo) LIKE LOWER(CONCAT('%', :solo, '%')))
             AND (:clima IS NULL OR LOWER(v.dscAdaptabilidadeClima) LIKE LOWER(CONCAT('%', :clima, '%')))
             AND (:codCategoria IS NULL OR v.tdCategoriaSemente.idtCategoriaSemente = :codCategoria)
           """)
    Page<TbVariedadeSemente> buscarComFiltros(
            @Param("nome") String nome,
            @Param("solo") String solo,
            @Param("clima") String clima,
            @Param("codCategoria") Long codCategoria,
            Pageable pageable
    );
}
