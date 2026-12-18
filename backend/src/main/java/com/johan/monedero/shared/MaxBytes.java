package com.johan.monedero.shared;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy= MaxBytesValidator.class)
public @interface MaxBytes {
    int max();
    String message() default "No puede ocupar más de {max} bytes";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}