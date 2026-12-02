package hiragi.innovatracker.exception;

/** O registro pedido não existe (HTTP 404). */
public final class ResourceNotFoundException extends DominioException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
