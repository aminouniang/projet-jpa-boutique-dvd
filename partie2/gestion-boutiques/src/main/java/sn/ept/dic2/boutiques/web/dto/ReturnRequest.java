package sn.ept.dic2.boutiques.web.dto;

import jakarta.validation.constraints.NotNull;

/** Retour d'un DVD, éventuellement dans une autre boutique que celle de la location. */
public record ReturnRequest(@NotNull Long storeId, @NotNull Long employeeId) {
}
