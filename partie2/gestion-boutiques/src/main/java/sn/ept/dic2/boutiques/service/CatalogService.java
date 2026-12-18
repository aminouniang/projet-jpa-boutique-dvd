package sn.ept.dic2.boutiques.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.ept.dic2.boutiques.domain.retail.CopyStatus;
import sn.ept.dic2.boutiques.exception.NotFoundException;
import sn.ept.dic2.boutiques.repository.CopyRepository;
import sn.ept.dic2.boutiques.repository.FilmRepository;
import sn.ept.dic2.boutiques.repository.StoreRepository;
import sn.ept.dic2.boutiques.web.dto.AvailabilityResponse;
import sn.ept.dic2.boutiques.web.dto.FilmSummary;
import sn.ept.dic2.boutiques.web.dto.StoreAvailability;
import sn.ept.dic2.boutiques.web.dto.StoreResponse;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final FilmRepository films;
    private final CopyRepository copies;
    private final StoreRepository stores;

    public CatalogService(FilmRepository films, CopyRepository copies, StoreRepository stores) {
        this.films = films;
        this.copies = copies;
        this.stores = stores;
    }

    public Page<FilmSummary> searchFilms(String title, Pageable pageable) {
        return films.findByTitleContainingIgnoreCase(title == null ? "" : title.trim(), pageable)
                .map(FilmSummary::from);
    }

    public List<StoreResponse> stores() {
        return stores.findAll().stream().map(StoreResponse::from).toList();
    }

    public AvailabilityResponse availability(Long storeId, Long filmId) {
        if (!stores.existsById(storeId)) {
            throw NotFoundException.of("Boutique", storeId);
        }
        if (!films.existsById(filmId)) {
            throw NotFoundException.of("Film", filmId);
        }
        long available = copies.countByFilmIdAndStoreIdAndStatus(filmId, storeId, CopyStatus.AVAILABLE);
        long total = copies.countByFilmIdAndStoreId(filmId, storeId);
        return new AvailabilityResponse(storeId, filmId, available, total);
    }

    public List<StoreAvailability> availabilityAcrossStores(Long filmId) {
        if (!films.existsById(filmId)) {
            throw NotFoundException.of("Film", filmId);
        }
        return copies.availabilityByStore(filmId, CopyStatus.AVAILABLE);
    }
}
