package com.johan.monedero.shared;

import java.nio.charset.StandardCharsets;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;


public class MaxBytesValidator implements ConstraintValidator<MaxBytes, String> {
    private int max;

    @Override
    public void initialize(MaxBytes annotation){
        this.max = annotation.max();    
    }

    @Override 
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {return true; }
        return value.getBytes(StandardCharsets.UTF_8).length <= max;
    }
}