package hiragi.innovatracker.exception;

/**
 * Erros de regra de negócio. A hierarquia é selada: o compilador conhece todos os subtipos,
 * então o {@code switch} do GlobalExceptionHandler não precisa de "default".
 */
public abstract sealed class DominioException extends RuntimeException
        permits ResourceNotFoundException, BusinessException {

    protected DominioException(String message) {
        super(message);
    }
}
