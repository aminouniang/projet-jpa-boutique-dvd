package sn.ept.dic2.boutiques.web.dto;

import sn.ept.dic2.boutiques.domain.catalog.Film;
import sn.ept.dic2.boutiques.domain.catalog.Rating;

/** Vue allégée d'un film pour les listes Angular (jamais d'entité JPA exposée en JSON). */
public record FilmSummary(Long id, String title, Short releaseYear, Rating rating, Integer lengthMinutes, String language) {

    public static FilmSummary from(Film film) {
        return new FilmSummary(film.getId(), film.getTitle(), film.getReleaseYear(), film.getRating(),
                film.getLengthMinutes(), film.getLanguage().getName());
    }
}
