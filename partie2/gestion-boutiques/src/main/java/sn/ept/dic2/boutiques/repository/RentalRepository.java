package sn.ept.dic2.boutiques.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import sn.ept.dic2.boutiques.domain.retail.Rental;

import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    @EntityGraph(attributePaths = {"copy", "copy.film", "store", "customer"})
    Optional<Rental> findWithDetailsById(Long id);

    /** Locations en cours d'un client, toutes boutiques confondues. */
    @EntityGraph(attributePaths = {"copy", "copy.film", "store"})
    List<Rental> findByCustomerIdAndReturnedAtIsNullOrderByDueAt(Long customerId);
}
