package com.faunatracker.fauna.specification;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.faunatracker.fauna.model.Observation;

public class ObservationSpecification {

    // Species Filter
    public static Specification<Observation> speciesContains(String species) {
        return (root, query, builder) ->
            species == null ? null : builder.like(
                builder.lower(root.get("species")), 
                "%" + species.toLowerCase() + "%" 
            );
    }

    // Date Filter
    public static Specification<Observation> dateBetween(LocalDate from, LocalDate to) {
        return (root, query, builder) -> {
            if (from != null && to != null && from.isAfter(to)) {
                throw new IllegalArgumentException("The 'from' date cannot be after the 'to' date.");
            }
            if (from != null && to != null) {
                return builder.between(
                    root.get("observedAt"),
                    from.atStartOfDay(),
                    to.plusDays(1).atStartOfDay().minusSeconds(1)
                );
            } else if (from != null) {
                return builder.greaterThanOrEqualTo(
                    root.get("observedAt"),
                    from.atStartOfDay()
                );
            } else if (to != null) {
                return builder.lessThanOrEqualTo(
                    root.get("observedAt"),
                    to.plusDays(1).atStartOfDay().minusSeconds(1)
                );
            } else {
                return null;
            }
        };
    }

    // Public Filter
    public static Specification<Observation> belongsToUserOrPublic(Long userId) {
        return (root, query, builder) -> builder.or(
            builder.equal(root.get("user").get("id"), userId),
            builder.isTrue(root.get("isPublic"))
        );
    }
}

