package com.pbo.tugasbesar.repositories.specifications;

import com.pbo.tugasbesar.entities.User;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {
    public static Specification<User> isDeleted() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.isNotNull(root.get("deletedAt"));
        };
    }

    public static Specification<User> isNotDeleted() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.isNull(root.get("deletedAt"));
        };
    }
}
