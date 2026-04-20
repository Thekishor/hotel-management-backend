package com.hotel_management.specification;

import com.hotel_management.entity.Room;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RoomSpecification {

    private RoomSpecification() {
    }

    public static Specification<Room> getSpecification(
            String roomType,
            BigDecimal price
    ) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (roomType != null && !roomType.isEmpty()) {
                predicates.add(cb.equal(root.get("roomType"), roomType));
            }

            if (price != null) {
                predicates.add(cb.equal(root.get("price"), price));
            }

            if (predicates.isEmpty()) {
                return cb.conjunction();
            }

            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }
}
