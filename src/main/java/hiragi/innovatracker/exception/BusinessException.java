package hiragi.innovatracker.exception;

/** Regra de negócio violada ou registro duplicado (HTTP 409). */
public final class BusinessException extends DominioException {

    public BusinessException(String message) {
        super(message);
    }
}
