package com.sachetto.autenticacao.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Documented
@Constraint(validatedBy = UserAcessoExistsValidator.class)
@Target({FIELD})
@Retention(RUNTIME)
public @interface UserAcessoExists {
  String message() default "{validation.user.acesso.not_found}";
  Class<?>[] groups() default {};
  Class<? extends Payload>[] payload() default {};
}
