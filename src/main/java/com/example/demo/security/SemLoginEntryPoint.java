package com.example.demo.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

// O QUE FAZ: responde 401 quando alguém chama a API sem token ou com um token inválido.
//
// POR QUE: o Spring Security barra essa chamada antes de ela chegar nos controllers.
// Aqui nós repassamos o erro para o TratadorDeErros, e a resposta sai no mesmo formato das outras.
@Component
public class SemLoginEntryPoint implements AuthenticationEntryPoint {

    private final BearerTokenAuthenticationEntryPoint respostaPadrao = new BearerTokenAuthenticationEntryPoint();
    private final HandlerExceptionResolver repassarErro;

    // Existe mais de um HandlerExceptionResolver no Spring, e o @Qualifier escolhe qual usar
    public SemLoginEntryPoint(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver repassarErro) {
        this.repassarErro = repassarErro;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException erro) {
        // Coloca o status 401 e o cabeçalho WWW-Authenticate, que é o padrão para tokens
        respostaPadrao.commence(request, response, erro);

        // Escreve o corpo da resposta, usando o TratadorDeErros
        repassarErro.resolveException(request, response, null, erro);
    }
}
