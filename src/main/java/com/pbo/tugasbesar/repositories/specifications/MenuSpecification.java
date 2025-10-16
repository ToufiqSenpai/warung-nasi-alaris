package com.pbo.tugasbesar.repositories.specifications;

import com.pbo.tugasbesar.entities.Menu;
import org.springframework.data.jpa.domain.Specification;

public class MenuSpecification {
    public static Specification<Menu> isDeleted() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.isNotNull(root.get("deletedAt"));
        };
    }

    public static Specification<Menu> isNotDeleted() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.isNull(root.get("deletedAt"));
        };
    }

    public static Specification<Menu> hasName(String name) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("name"), name);
    }
}
