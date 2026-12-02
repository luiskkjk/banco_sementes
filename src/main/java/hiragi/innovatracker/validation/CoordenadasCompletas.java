package hiragi.innovatracker.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Latitude e longitude devem vir juntas ou nenhuma das duas. */
@Documented
@Constraint(validatedBy = CoordenadasCompletasValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CoordenadasCompletas {

    String message() default "Informe latitude e longitude juntas, ou nenhuma das duas";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
