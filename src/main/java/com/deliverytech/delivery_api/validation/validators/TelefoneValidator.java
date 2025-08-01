package com.deliverytech.delivery_api.validation.validators;

import com.deliverytech.delivery_api.validation.anotations.ValidTelefone;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TelefoneValidator implements ConstraintValidator<ValidTelefone, String> {

    @Override
    public boolean isValid(String telefone, ConstraintValidatorContext context) {
        if (telefone == null || telefone.isBlank()) {
            return true; 
        }
        // Remove caracteres não numéricos e verifica se tem 10 ou 11 dígitos
        String digitos = telefone.replaceAll("[^0-9]", "");
        return digitos.matches("^[0-9]{10,11}$");
    }
}