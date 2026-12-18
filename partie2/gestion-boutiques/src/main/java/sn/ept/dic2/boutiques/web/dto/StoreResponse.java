package sn.ept.dic2.boutiques.web.dto;

import sn.ept.dic2.boutiques.domain.retail.Store;
import sn.ept.dic2.boutiques.domain.retail.StoreStatus;

public record StoreResponse(Long id, String code, String name, String currency, StoreStatus status) {

    public static StoreResponse from(Store store) {
        return new StoreResponse(store.getId(), store.getCode(), store.getName(), store.getCurrency(), store.getStatus());
    }
}
