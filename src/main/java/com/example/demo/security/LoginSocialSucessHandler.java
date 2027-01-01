package com.example.demo.security;

import com.example.demo.controller.data.pessoas.PessoaEntity;
import com.example.demo.service.loginService.RefreshTokenService;
import com.example.demo.service.pessoasService.BuscarPessoa;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

// O QUE FAZ: roda logo depois que o login com o Google dá certo. Procura no nosso banco
// o email que o Google enviou, entrega o cookie do refresh token e volta para o front.
// O front então chama POST /auth/refresh e recebe o access token.
//
// POR QUE: o Google confirma quem é a pessoa, mas não sabe se ela tem cadastro aqui.
// E o access token não vai na URL, porque ficaria salvo no histórico do navegador.
@Component
public class LoginSocialSucessHandler implements AuthenticationSuccessHandler {

    private final BuscarPessoa buscarPessoa;
    private final RefreshTokenService refreshTokenService;
    private final String urlDoFront;

    public LoginSocialSucessHandler(BuscarPessoa buscarPessoa, RefreshTokenService refreshTokenService,
                                    @Value("${login.url-do-front}") String urlDoFront) {
        this.buscarPessoa = buscarPessoa;
        this.refreshTokenService = refreshTokenService;
        this.urlDoFront = urlDoFront;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        // Principal é o usuário autenticado, com os dados enviados pelo Google
        OAuth2User usuarioDoGoogle = (OAuth2User) authentication.getPrincipal();
        String email = usuarioDoGoogle.getAttribute("email");

        Optional<PessoaEntity> pessoa = buscarPessoa.porEmail(email);
        if (pessoa.isEmpty()) {
            // O Spring trata este erro e manda a pessoa para o failureUrl,
            // que está no SecurityConfiguration
            throw new UsernameNotFoundException("Não existe um cadastro com esse email");
        }

        ResponseCookie cookie = refreshTokenService.criarCookie(pessoa.get());
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        response.sendRedirect(urlDoFront);
    }
}
