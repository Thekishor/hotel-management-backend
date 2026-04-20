package com.hotel_management.specification;

import com.hotel_management.entity.Booking;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingSpecification {

    private BookingSpecification() {
    }

    public static Specification<Booking> getSpecification(
            LocalDate checkInDate,
            LocalDate checkOutDate
    ) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (checkInDate != null) {
                predicates.add(cb.equal(root.get("checkInDate"), checkInDate));
            }

            if (checkOutDate != null) {
                predicates.add(cb.equal(root.get("checkOutDate"), checkOutDate));
            }

            if (predicates.isEmpty()) {
                return cb.conjunction();
            }

            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }
}
