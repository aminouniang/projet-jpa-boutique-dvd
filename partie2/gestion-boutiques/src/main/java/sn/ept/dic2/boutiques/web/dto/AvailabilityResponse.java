package sn.ept.dic2.boutiques.web.dto;

public record AvailabilityResponse(Long storeId, Long filmId, long available, long total) {
}
