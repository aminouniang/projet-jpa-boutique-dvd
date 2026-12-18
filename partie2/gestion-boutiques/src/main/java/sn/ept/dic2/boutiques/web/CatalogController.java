package sn.ept.dic2.boutiques.web;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sn.ept.dic2.boutiques.service.CatalogService;
import sn.ept.dic2.boutiques.web.dto.AvailabilityResponse;
import sn.ept.dic2.boutiques.web.dto.FilmSummary;
import sn.ept.dic2.boutiques.web.dto.StoreAvailability;
import sn.ept.dic2.boutiques.web.dto.StoreResponse;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    /** GET /api/films?title=pirogue&amp;page=0&amp;size=20 */
    @GetMapping("/films")
    public Page<FilmSummary> films(@RequestParam(required = false) String title,
                                   @PageableDefault(size = 20, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
        return catalog.searchFilms(title, pageable);
    }

    /** GET /api/films/{filmId}/availability : où trouver ce film dans l'enseigne ? */
    @GetMapping("/films/{filmId}/availability")
    public List<StoreAvailability> availabilityAcrossStores(@PathVariable Long filmId) {
        return catalog.availabilityAcrossStores(filmId);
    }

    @GetMapping("/stores")
    public List<StoreResponse> stores() {
        return catalog.stores();
    }

    @GetMapping("/stores/{storeId}/films/{filmId}/availability")
    public AvailabilityResponse availability(@PathVariable Long storeId, @PathVariable Long filmId) {
        return catalog.availability(storeId, filmId);
    }
}
