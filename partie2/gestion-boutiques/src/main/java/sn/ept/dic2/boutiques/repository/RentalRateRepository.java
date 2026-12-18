package sn.ept.dic2.boutiques.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sn.ept.dic2.boutiques.domain.retail.RentalRate;

import java.time.LocalDate;
import java.util.List;

public interface RentalRateRepository extends JpaRepository<RentalRate, Long> {

    /** Tarifs d'un film dans une boutique en vigueur à une date, le plus récent en premier. */
    @Query("""
            SELECT r FROM RentalRate r
            WHERE r.store.id = :storeId
              AND r.film.id = :filmId
              AND r.validFrom <= :date
              AND (r.validTo IS NULL OR r.validTo >= :date)
            ORDER BY r.validFrom DESC
            """)
    List<RentalRate> findApplicable(@Param("storeId") Long storeId,
                                    @Param("filmId") Long filmId,
                                    @Param("date") LocalDate date);
}
