package com.deliverytech.delivery_api.validation.anotations;


import com.deliverytech.delivery_api.validation.validators.CategoriaValidator;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = CategoriaValidator.class) 
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCategoria {

    String message() default "Categoria do restaurante inválida";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    
}
