package com.trokr.exception;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // Método auxiliar para padronizar todos os ProblemDetails
    private ProblemDetail criarProblema(HttpStatus status, String titulo, String codigo, String detalhe, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalhe);
        pd.setTitle(titulo);
        pd.setType(URI.create("https://trokr.com/erros/" + codigo.toLowerCase()));
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperty("codigo", codigo);
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    // 1. Recurso Não Encontrado (404)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleRecursoNaoEncontrado(TrokrException ex, HttpServletRequest request) {
        return criarProblema(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getCodigo(), ex.getMessage(), request);
    }

    // 2. Transição Inválida (409)
    @ExceptionHandler(TransicaoInvalidaException.class)
    public ProblemDetail handleTransicaoInvalida(TransicaoInvalidaException ex, HttpServletRequest request) {
        return criarProblema(HttpStatus.CONFLICT, "Transição inválida", ex.getCodigo(), ex.getMessage(), request);
    }

    // 3. Regra de Negócio (422)
    @ExceptionHandler(RegraNegocioException.class)
    public ProblemDetail handleRegraNegocio(RegraNegocioException ex, HttpServletRequest request) {
        return criarProblema(HttpStatus.UNPROCESSABLE_ENTITY, "Violação de regra de negócio", ex.getCodigo(), ex.getMessage(), request);
    }

    // 4. Conflito de Concorrência do Hibernate (@Version - 409)
    @ExceptionHandler(org.springframework.dao.OptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(org.springframework.dao.OptimisticLockingFailureException ex, HttpServletRequest request) {
        log.warn("Conflito de concorrência detectado: {}", ex.getMessage());
        return criarProblema(
                HttpStatus.CONFLICT,
                "Conflito de concorrência",
                "PROPOSTA_ALTERADA_CONCORRENTEMENTE",
                "O registro foi modificado por outra transação. Tente novamente.",
                request
        );
    }

    // 5. Tratamento de Validação de Campos (@Valid - 400)
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Foram encontrados erros de validação nos campos.");
        pd.setTitle("Dados inválidos");
        pd.setProperty("codigo", "VALIDACAO");
        pd.setProperty("timestamp", Instant.now());

        var campos = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new CampoErro(error.getField(), error.getDefaultMessage()))
                .toList();

        pd.setProperty("campos", campos);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(pd);
    }

    // 6. JSON malformado ou enum/valor inválido no corpo (400 - REQUISICAO_INVALIDA)
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido, malformado ou com valor não permitido."
        );
        pd.setTitle("Requisição inválida");
        pd.setProperty("codigo", "REQUISICAO_INVALIDA");
        pd.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(pd);
    }

    // 7. Tipo de parâmetro inválido na URL (400 - REQUISICAO_INVALIDA)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return criarProblema(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "REQUISICAO_INVALIDA",
                "Parâmetro inválido na URL: " + ex.getName(),
                request
        );
    }

    // 8. Rota inexistente (404 - ROTA_NAO_ENCONTRADA)
    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(
            NoResourceFoundException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();

        ProblemDetail pd = criarProblema(
                HttpStatus.NOT_FOUND,
                "Rota não encontrada",
                "ROTA_NAO_ENCONTRADA",
                "A rota solicitada não existe.",
                servletRequest
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    // 9. Método HTTP não suportado (405 - METODO_NAO_SUPORTADO)
    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();

        ProblemDetail pd = criarProblema(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Método não suportado",
                "METODO_NAO_SUPORTADO",
                "O método HTTP " + ex.getMethod() + " não é suportado para esta rota.",
                servletRequest
        );

        HttpHeaders responseHeaders = new HttpHeaders();
        if (headers != null) {
            responseHeaders.putAll(headers);
        }
        if (ex.getSupportedHttpMethods() != null && !ex.getSupportedHttpMethods().isEmpty()) {
            responseHeaders.setAllow(ex.getSupportedHttpMethods());
        }

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(responseHeaders)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    // Record auxiliar para estruturar os erros de campo
    private record CampoErro(String campo, String mensagem) {}

    // 10. Erro Genérico / Inesperado (500)
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleErroInesperado(Exception ex, HttpServletRequest request) {
        String ocorrencia = UUID.randomUUID().toString();
        log.error("Erro interno inesperado [Ocorrência: {}]: ", ocorrencia, ex);

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro interno inesperado no servidor.");
        pd.setTitle("Erro interno");
        pd.setType(URI.create("https://trokr.com/erros/erro_interno"));
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperty("codigo", "ERRO_INTERNO");
        pd.setProperty("ocorrencia", ocorrencia);
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }
}