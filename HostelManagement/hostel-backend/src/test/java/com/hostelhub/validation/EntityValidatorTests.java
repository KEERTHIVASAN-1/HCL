package com.hostelhub.validation;

import com.hostelhub.entity.HostelBlock;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EntityValidatorTests {

    @Test
    void validateRejectsMissingRequiredFields() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        try {
            EntityValidator entityValidator = new EntityValidator(factory.getValidator());

            assertThrows(
                    ConstraintViolationException.class,
                    () -> entityValidator.validate(new HostelBlock())
            );
        } finally {
            factory.close();
        }
    }

    @Test
    void validateAllowsValidEntity() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        try {
            EntityValidator entityValidator = new EntityValidator(factory.getValidator());
            HostelBlock hostelBlock = new HostelBlock();
            hostelBlock.setCode("A");
            hostelBlock.setName("Block A");

            assertDoesNotThrow(() -> entityValidator.validate(hostelBlock));
        } finally {
            factory.close();
        }
    }
}
