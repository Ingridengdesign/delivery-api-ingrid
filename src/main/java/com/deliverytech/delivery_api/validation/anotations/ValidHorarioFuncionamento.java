package com.deliverytech.delivery_api.validation.anotations;

import com.deliverytech.delivery_api.validation.validators.HorarioFuncionamentoValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = HorarioFuncionamentoValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidHorarioFuncionamento {
    String message() default "Formato do horário de funcionamento inválido. Use HH:MM-HH:MM";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}