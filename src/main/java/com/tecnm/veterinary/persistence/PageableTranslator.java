package com.tecnm.veterinary.persistence;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Sort properties in the public API use the domain (JSON) field names
 * (price, name, dateTime...), but the JPA entities use Spanish field names
 * (precio, nombre, fechaHora...). This translates a client Pageable so
 * sorting works with the names the API actually documents. Properties
 * without a mapping are passed through unchanged.
 */
public final class PageableTranslator {

    private PageableTranslator() {
    }

    public static Pageable translate(Pageable pageable, Map<String, String> mapping) {
        if (pageable == null || pageable.getSort().isUnsorted()) {
            return pageable;
        }
        List<Sort.Order> orders = new ArrayList<>();
        for (Sort.Order order : pageable.getSort()) {
            String mapped = mapping.getOrDefault(order.getProperty(), order.getProperty());
            orders.add(new Sort.Order(order.getDirection(), mapped, order.getNullHandling()));
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
    }
}
