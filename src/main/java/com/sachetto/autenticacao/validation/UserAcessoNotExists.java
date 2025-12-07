package com.sachetto.autenticacao.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Documented
@Constraint(validatedBy = UserAcessoNotExistsValidator.class)
@Target({FIELD})
@Retention(RUNTIME)
public @interface UserAcessoNotExists {
  String message() default "{validation.user.acesso.already_exists}";
  Class<?>[] groups() default {};
  Class<? extends Payload>[] payload() default {};
}

