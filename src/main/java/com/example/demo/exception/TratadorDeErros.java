package com.example.demo.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

// O QUE FAZ: recebe os erros de todos os controllers e monta a resposta para o front.
// Exemplo: o service lança NaoEncontradoException, e aqui ela vira o status 404.
//
// POR QUE: os controllers não precisam de try/catch, e o front sempre recebe o erro
// no mesmo formato, com a mensagem no campo "detail".
//
// O ResponseEntityExceptionHandler é do Spring e já trata os erros comuns,
// como rota que não existe (404) e método errado (405).
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    // Dado inválido. Exemplo: CPF com dígitos errados
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail dadoInvalido(IllegalArgumentException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, erro.getMessage());
    }

    // Email ou senha errados, ou refresh token que não vale mais
    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail loginRecusado(BadCredentialsException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, erro.getMessage());
    }

    // Chamada sem token, ou com token vencido ou alterado
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail semLogin(AuthenticationException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Faça login para continuar");
    }

    // Está logado, mas a permissão não é suficiente. Exemplo: USER em rota de ADMIN
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail semPermissao(AccessDeniedException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Você não tem permissão para fazer isso");
    }

    @ExceptionHandler(NaoEncontradoException.class)
    public ProblemDetail naoEncontrado(NaoEncontradoException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler(CadastroDuplicadoException.class)
    public ProblemDetail cadastroDuplicado(CadastroDuplicadoException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
    }

    // O banco recusou a mudança. Exemplo: dois cadastros com o mesmo email no mesmo instante.
    // A mensagem original mostra SQL, então ela vai só para o log
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail recusadoPeloBanco(DataIntegrityViolationException erro) {
        log.warn("O banco recusou a mudança", erro);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Esse dado já existe ou está em uso");
    }

    // Qualquer erro que não foi previsto acima. O front recebe uma mensagem genérica,
    // e os detalhes ficam no log, para você descobrir a causa
    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInesperado(Exception erro) {
        log.error("Erro inesperado", erro);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno. Tente novamente mais tarde");
    }

    // O @Valid encontrou campos inválidos. Diz qual campo está errado e por quê.
    // Exemplo: "erros": { "email": "Email não pode ser vazio" }
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException erro,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> erros = new LinkedHashMap<>();
        for (FieldError campo : erro.getBindingResult().getFieldErrors()) {
            erros.put(campo.getField(), campo.getDefaultMessage());
        }

        ProblemDetail resposta = ProblemDetail.forStatusAndDetail(status, "Confira os campos enviados");
        resposta.setProperty("erros", erros);
        return handleExceptionInternal(erro, resposta, headers, status, request);
    }

    // O corpo da requisição está vazio ou não é um JSON válido. Exemplo: faltou fechar uma chave
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException erro,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        ProblemDetail resposta = ProblemDetail.forStatusAndDetail(status, "O JSON enviado é inválido");
        return handleExceptionInternal(erro, resposta, headers, status, request);
    }
}
