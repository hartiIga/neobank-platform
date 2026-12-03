package com.example.accountservice.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;
import java.util.stream.Stream;

public class ValueOfEnumValidator implements ConstraintValidator<ValueOfEnum, CharSequence> {

    private List<String> acceptedValues;

    @Override
    public void initialize(ValueOfEnum constraintAnnotation) {
       acceptedValues = Stream.of(constraintAnnotation.enumClass().getEnumConstants())
               .map(Enum::name)
               .toList();
    }

    @Override
    public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;// on laisse le @NotNull gérer le cas si nécessaire
        }
        return acceptedValues.contains(value.toString());
    }
}
