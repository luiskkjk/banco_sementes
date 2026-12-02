package hiragi.innovatracker.validation;

import java.math.BigDecimal;

/** Implementada pelos DTOs que recebem uma posição geográfica. */
public interface PossuiCoordenadas {

    BigDecimal latitude();

    BigDecimal longitude();
}
