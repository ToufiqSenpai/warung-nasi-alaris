package com.pbo.tugasbesar.validator;

import com.pbo.tugasbesar.entities.Menu;
import com.pbo.tugasbesar.repositories.MenuRepository;
import com.pbo.tugasbesar.repositories.specifications.MenuSpecification;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.data.jpa.domain.Specification;

public class UniqueMenuNameValidator implements ConstraintValidator<UniqueMenuName, String> {
    private final MenuRepository menuRepository;

    public UniqueMenuNameValidator(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        Specification<Menu> specification = MenuSpecification.isNotDeleted()
                .and(MenuSpecification.hasName(s));

        return !menuRepository.exists(specification);
    }
}
