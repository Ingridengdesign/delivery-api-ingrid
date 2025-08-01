package com.deliverytech.delivery_api.validation.validators;

import com.deliverytech.delivery_api.validation.anotations.ValidHorarioFuncionamento;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class HorarioFuncionamentoValidator implements ConstraintValidator<ValidHorarioFuncionamento, String> {

    private static final String HORARIO_REGEX = "^([01]\\d|2[0-3]):[0-5]\\d-([01]\\d|2[0-3]):[0-5]\\d$";

    @Override
    public boolean isValid(String horario, ConstraintValidatorContext context) {
        if (horario == null || horario.isBlank()) {
            return true;
        }

        // 1. Verifica se o formato geral está correto
        if (!horario.matches(HORARIO_REGEX)) {
            return false;
        }

        // 2. (Bônus) Verifica se o horário de fechamento é depois do de abertura
        try {
            String[] partes = horario.split("-");
            LocalTime abertura = LocalTime.parse(partes[0]);
            LocalTime fechamento = LocalTime.parse(partes[1]);
            
            return fechamento.isAfter(abertura);
        } catch (DateTimeParseException | ArrayIndexOutOfBoundsException e) {
            // Se a conversão falhar, o formato é inválido
            return false;
        }
    }
}