package hiragi.innovatracker.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CoordenadasCompletasValidator implements ConstraintValidator<CoordenadasCompletas, PossuiCoordenadas> {

    @Override
    public boolean isValid(PossuiCoordenadas valor, ConstraintValidatorContext context) {
        if (valor == null || (valor.latitude() == null) == (valor.longitude() == null)) {
            return true;
        }
        // aponta o erro para o campo que ficou faltando
        String campo = valor.latitude() == null ? "vlrLatitudeComunidade" : "vlrLongitudeComunidade";
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode(campo)
                .addConstraintViolation();
        return false;
    }
}
