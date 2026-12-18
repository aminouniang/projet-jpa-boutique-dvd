package sn.ept.dic2.boutiques.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Demande de location saisie en caisse.
 *
 * @param payment paiement immédiat facultatif (null = paiement différé)
 */
public record RentalRequest(
        @NotNull Long storeId,
        @NotBlank String barcode,
        @NotNull Long customerId,
        @NotNull Long employeeId,
        @Valid PaymentInfo payment) {
}
