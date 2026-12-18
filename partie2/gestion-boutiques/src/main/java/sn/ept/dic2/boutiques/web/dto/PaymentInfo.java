package sn.ept.dic2.boutiques.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import sn.ept.dic2.boutiques.domain.retail.PaymentMethod;

public record PaymentInfo(@NotNull PaymentMethod method, @Size(max = 60) String reference) {
}
