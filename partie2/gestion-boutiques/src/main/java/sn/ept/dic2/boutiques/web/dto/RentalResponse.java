package sn.ept.dic2.boutiques.web.dto;

import sn.ept.dic2.boutiques.domain.retail.Rental;

import java.math.BigDecimal;
import java.time.Instant;

public record RentalResponse(
        Long id,
        String filmTitle,
        String barcode,
        Long storeId,
        Long customerId,
        Instant rentedAt,
        Instant dueAt,
        Instant returnedAt,
        Long returnStoreId,
        BigDecimal price,
        BigDecimal lateFee,
        String currency) {

    public static RentalResponse from(Rental rental) {
        return new RentalResponse(
                rental.getId(),
                rental.getCopy().getFilm().getTitle(),
                rental.getCopy().getBarcode(),
                rental.getStore().getId(),
                rental.getCustomer().getId(),
                rental.getRentedAt(),
                rental.getDueAt(),
                rental.getReturnedAt(),
                rental.getReturnStore() == null ? null : rental.getReturnStore().getId(),
                rental.getPrice(),
                rental.getLateFee(),
                rental.getStore().getCurrency());
    }
}
