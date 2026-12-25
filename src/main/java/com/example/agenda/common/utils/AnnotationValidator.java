package com.example.agenda.common.utils;
import jakarta.validation.*;

public class AnnotationValidator {
    private static final AnnotationValidator INSTANCE =
            new AnnotationValidator();

    private final ValidatorFactory factory =
            Validation.buildDefaultValidatorFactory();

    private final Validator validator = factory.getValidator();

    private AnnotationValidator() {}

    public static AnnotationValidator getInstance() {
        return INSTANCE;
    }

    public <T> void validate(T object) {
        var violations = validator.validate(object);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    public void close() {
        factory.close();
    }
}
