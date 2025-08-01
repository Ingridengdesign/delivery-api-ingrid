package com.deliverytech.delivery_api.validation.validators;

import java.util.Arrays;
import java.util.List;

import com.deliverytech.delivery_api.validation.anotations.ValidCategoria;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CategoriaValidator implements ConstraintValidator<ValidCategoria, String> {
    private final List<String> categoriasPermitidas = Arrays.asList(
        "Italiana", "Hamburgueria", "Japonesa", "Brasileira", "Sobremesa"
    );

    @Override
    public boolean isValid(String categoria, ConstraintValidatorContext context) {
        if (categoria == null || categoria.isBlank()) {
            return true;
        }
        return categoriasPermitidas.contains(categoria);
    }
}