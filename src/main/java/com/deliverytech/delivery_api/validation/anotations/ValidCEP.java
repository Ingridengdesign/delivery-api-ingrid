package com.deliverytech.delivery_api.validation.anotations;

import com.deliverytech.delivery_api.validation.validators.CEPValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CEPValidator.class) 
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCEP {
    String message() default "Formato de CEP inválido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}