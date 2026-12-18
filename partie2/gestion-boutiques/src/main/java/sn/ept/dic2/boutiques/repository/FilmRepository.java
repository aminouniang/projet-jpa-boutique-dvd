package sn.ept.dic2.boutiques.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import sn.ept.dic2.boutiques.domain.catalog.Film;

public interface FilmRepository extends JpaRepository<Film, Long> {

    /** Recherche paginée par titre ; la langue est chargée dans la même requête (pas de N+1). */
    @EntityGraph(attributePaths = "language")
    Page<Film> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
