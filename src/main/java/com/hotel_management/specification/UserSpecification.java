package com.hotel_management.specification;

import com.hotel_management.entity.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {
    private UserSpecification() {
    }

    public static Specification<User> getSpecification(String search) {
        return (root, query, criteriaBuilder) -> {

            if (search == null || search.isEmpty()) {
                criteriaBuilder.conjunction();
            }

            List<Predicate> list = new ArrayList<>();

            list.add(criteriaBuilder.like(root.get("firstName"), "%" + search + "%"));
            list.add(criteriaBuilder.like(root.get("lastName"), "%" + search + "%"));

            return criteriaBuilder.or(list.toArray(new Predicate[0]));
        };
    }
}
