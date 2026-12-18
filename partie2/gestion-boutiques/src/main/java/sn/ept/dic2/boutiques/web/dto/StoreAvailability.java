package sn.ept.dic2.boutiques.web.dto;

/** Disponibilité d'un film dans une boutique. */
public record StoreAvailability(Long storeId, String storeCode, String storeName, Long available, Long total) {
}
