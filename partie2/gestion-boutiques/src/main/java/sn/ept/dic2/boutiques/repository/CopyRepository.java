package sn.ept.dic2.boutiques.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sn.ept.dic2.boutiques.domain.retail.Copy;
import sn.ept.dic2.boutiques.domain.retail.CopyStatus;
import sn.ept.dic2.boutiques.web.dto.StoreAvailability;

import java.util.List;
import java.util.Optional;

public interface CopyRepository extends JpaRepository<Copy, Long> {

    @EntityGraph(attributePaths = {"film", "store"})
    Optional<Copy> findByBarcode(String barcode);

    long countByFilmIdAndStoreIdAndStatus(Long filmId, Long storeId, CopyStatus status);

    long countByFilmIdAndStoreId(Long filmId, Long storeId);

    /** Disponibilité d'un film dans TOUTES les boutiques, en une seule requête agrégée. */
    @Query("""
            SELECT new sn.ept.dic2.boutiques.web.dto.StoreAvailability(
                       s.id, s.code, s.name,
                       SUM(CASE WHEN c.status = :available THEN 1L ELSE 0L END),
                       COUNT(c))
            FROM Copy c JOIN c.store s
            WHERE c.film.id = :filmId
            GROUP BY s.id, s.code, s.name
            ORDER BY s.name
            """)
    List<StoreAvailability> availabilityByStore(@Param("filmId") Long filmId,
                                                @Param("available") CopyStatus available);
}
