package hiragi.innovatracker.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tratamento padronizado de erros conforme a RFC 9457 (application/problem+json).
 *
 * Estende {@link ResponseEntityExceptionHandler}, que já cobre os erros do próprio Spring MVC
 * (rota inexistente, método HTTP errado, tipo de conteúdo não suportado...). Sem isso, esses casos
 * cairiam no handler genérico e voltariam como 500.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String TIPO_BASE = "https://seedtracker.local/errors/";

    // 404 e 409: pattern matching em switch sobre a hierarquia selada (sem default)
    @ExceptionHandler(DominioException.class)
    public ProblemDetail handleDominio(DominioException ex, HttpServletRequest request) {
        return switch (ex) {
            case ResourceNotFoundException e ->
                    problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", e.getMessage(), request, "resource-not-found");
            case BusinessException e ->
                    problema(HttpStatus.CONFLICT, "Violação de regra de negócio", e.getMessage(), request, "business-rule-violation");
        };
    }

    // 400: @Valid falhou. Devolve o erro de cada campo em "campos".
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(erro -> campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));

        ProblemDetail problem = problema(HttpStatus.BAD_REQUEST, "Erro de validação",
                "Um ou mais campos estão inválidos.", request, "validation-error");
        problem.setProperty("campos", campos);
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    // 400: JSON malformado, data em formato inválido, tipo errado em um campo...
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        ProblemDetail problem = problema(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido",
                "O corpo da requisição está malformado ou contém valores em formato inválido (ex.: data fora de AAAA-MM-DD).",
                request, "malformed-request");
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    // 400: parâmetro de URL com tipo incompatível (ex.: /api/guardioes/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String msg = "Valor inválido para o parâmetro '%s': %s".formatted(ex.getName(), ex.getValue());
        return problema(HttpStatus.BAD_REQUEST, "Parâmetro inválido", msg, request, "invalid-parameter");
    }

    // 400: ?sort= com campo que não existe
    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail handlePropertyReference(PropertyReferenceException ex, HttpServletRequest request) {
        String msg = "Campo de ordenação inválido: '%s'".formatted(ex.getPropertyName());
        return problema(HttpStatus.BAD_REQUEST, "Parâmetro inválido", msg, request, "invalid-parameter");
    }

    // O JPA embrulha o erro de ?sort= inválido nesta exceção
    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ProblemDetail handleUsoInvalido(InvalidDataAccessApiUsageException ex, HttpServletRequest request) {
        if (ex.getCause() instanceof PropertyReferenceException pre) {
            return handlePropertyReference(pre, request);
        }
        log.error("Erro não tratado em {}", request.getRequestURI(), ex);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor",
                "Ocorreu um erro inesperado. Contate o suporte.", request, "internal-server-error");
    }

    // 401 / 403: pattern matching em switch sobre o tipo da exceção de autenticação
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return switch (ex) {
            case DisabledException e ->
                    problema(HttpStatus.FORBIDDEN, "Acesso negado", e.getMessage(), request, "forbidden");
            case BadCredentialsException e ->
                    problema(HttpStatus.UNAUTHORIZED, "Não autorizado", e.getMessage(), request, "unauthorized");
            default ->
                    problema(HttpStatus.UNAUTHORIZED, "Não autorizado", "Autenticação necessária.", request, "unauthorized");
        };
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return problema(HttpStatus.FORBIDDEN, "Acesso negado",
                "Você não tem permissão para acessar este recurso.", request, "access-denied");
    }

    /**
     * 409: restrição do banco violada. É a última barreira: duas requisições simultâneas podem
     * passar juntas pela checagem do service. O nome da constraint (padrão do dicionário de dados)
     * indica qual regra foi violada.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Violação de integridade: {}", ex.getMostSpecificCause().getMessage());

        String constraint = ex.getCause() instanceof ConstraintViolationException cve
                && cve.getConstraintName() != null ? cve.getConstraintName() : "";

        String detalhe = switch (constraint) {
            case "uk_categoria_semente_sgl_categoria_semente" -> "Já existe uma categoria com esta sigla.";
            case "uk_categoria_semente_nme_categoria_semente" -> "Já existe uma categoria com este nome.";
            case "uk_variedade_semente_nme_popular_variedade_semente" -> "Já existe uma variedade com este nome popular.";
            case "uk_guardiao_cpf_guardiao" -> "Já existe um guardião com este CPF.";
            case "uk_guardiao_eml_guardiao" -> "Já existe um guardião com este e-mail.";
            case "uk_comunidade_nme_comunidade" -> "Já existe uma comunidade com este nome.";
            case "uk_guardiao_comunidade_cod_guardiao_cod_comunidade" -> "O guardião já está vinculado a esta comunidade.";
            case String c when c.startsWith("fk_") -> "O registro está relacionado a outros dados e não pode ser removido.";
            default -> "A operação viola uma restrição de integridade do banco de dados.";
        };
        return problema(HttpStatus.CONFLICT, "Conflito de integridade de dados", detalhe, request, "data-integrity-violation");
    }

    // 500: qualquer erro inesperado
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Erro não tratado em {}", request.getRequestURI(), ex);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor",
                "Ocorreu um erro inesperado. Contate o suporte.", request, "internal-server-error");
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe,
                                   HttpServletRequest request, String slug) {
        return montar(status, titulo, detalhe, request.getRequestURI(), slug);
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe,
                                   WebRequest request, String slug) {
        String caminho = request instanceof ServletWebRequest swr ? swr.getRequest().getRequestURI() : null;
        return montar(status, titulo, detalhe, caminho, slug);
    }

    private ProblemDetail montar(HttpStatus status, String titulo, String detalhe, String caminho, String slug) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalhe);
        problem.setTitle(titulo);
        problem.setType(URI.create(TIPO_BASE + slug));
        if (caminho != null) {
            problem.setInstance(URI.create(caminho));
        }
        problem.setProperty("timestamp", OffsetDateTime.now());
        return problem;
    }
}
