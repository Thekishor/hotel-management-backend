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

    public static Specification<User> getSpecification(List<String> roles, String fullName, Date createdDate, Date lastModifiedDate) {
        return (root, query, criteriaBuilder) -> {

            List<Predicate> list = new ArrayList<>();

            if (roles != null) {
                list.add(criteriaBuilder.equal(root.get("role"), roles));
            }

            if (fullName != null && !fullName.isEmpty()) {
                list.add(criteriaBuilder.equal(root.get("fullName"), fullName));
            }

            if (createdDate != null) {
                list.add(criteriaBuilder.equal(root.get("createdDate"), createdDate));
            }

            if (lastModifiedDate != null) {
                list.add(criteriaBuilder.equal(root.get("lastModifiedDate"), lastModifiedDate));
            }
            return criteriaBuilder.or(list.toArray(new Predicate[0]));
        };
    }
}
