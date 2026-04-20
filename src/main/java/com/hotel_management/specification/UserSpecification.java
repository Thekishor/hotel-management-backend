package com.hotel_management.specification;

import com.hotel_management.entity.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class UserSpecification {

    private UserSpecification() {
    }

    public static Specification<User> getSpecification(
            List<String> roles,
            String fullName,
            Date createdDate,
            Date lastModifiedDate
    ) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (roles != null && !roles.isEmpty()) {
                predicates.add(root.get("role").in(roles));
            }

            if (fullName != null && !fullName.isEmpty()) {
                predicates.add(cb.equal(root.get("fullName"), fullName));
            }

            if (createdDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdDate"), createdDate));
            }

            if (lastModifiedDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("lastModifiedDate"), lastModifiedDate));
            }

            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }
}
