package com.example.demo.controller;

import com.example.demo.controller.data.pessoas.PessoaEntity;
import com.example.demo.dto.login.LoginDTO;
import com.example.demo.dto.login.PessoaLogada;
import com.example.demo.dto.login.TokenResposta;
import com.example.demo.security.CustomAuthenticationProvider;
import com.example.demo.service.loginService.AccessTokenService;
import com.example.demo.service.loginService.RefreshTokenService;
import com.example.demo.service.pessoasService.BuscarPessoa;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final CustomAuthenticationProvider authenticationProvider;
    private final AccessTokenService accessTokenService;
    private final RefreshTokenService refreshTokenService;
    private final BuscarPessoa buscarPessoa;

    public AuthController(CustomAuthenticationProvider authenticationProvider,
                          AccessTokenService accessTokenService,
                          RefreshTokenService refreshTokenService,
                          BuscarPessoa buscarPessoa) {
        this.authenticationProvider = authenticationProvider;
        this.accessTokenService = accessTokenService;
        this.refreshTokenService = refreshTokenService;
        this.buscarPessoa = buscarPessoa;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {
            Authentication dadosDigitados =
                    new UsernamePasswordAuthenticationToken(loginDTO.email(), loginDTO.senha());
            Authentication login = authenticationProvider.authenticate(dadosDigitados);

            PessoaEntity pessoa = (PessoaEntity) login.getPrincipal();
            return entregarTokens(pessoa);
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    // Troca o refresh token do cookie por um access token novo e um cookie novo
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(name = RefreshTokenService.NOME_DO_COOKIE, defaultValue = "") String refreshToken) {
        try {
            PessoaEntity pessoa = refreshTokenService.usar(refreshToken);
            return entregarTokens(pessoa);
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @CookieValue(name = RefreshTokenService.NOME_DO_COOKIE, defaultValue = "") String refreshToken) {
        refreshTokenService.apagar(refreshToken);

        ResponseCookie cookieVazio = refreshTokenService.cookieVazio();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieVazio.toString())
                .body("Logout feito com sucesso!");
    }

    // Diz ao front quem está logado
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        Optional<PessoaEntity> pessoa = buscarPessoa.porEmail(authentication.getName());
        if (pessoa.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Faça login novamente");
        }
        return ResponseEntity.ok(new PessoaLogada(pessoa.get()));
    }

    // O access token vai no corpo da resposta, e o refresh token vai no cookie
    private ResponseEntity<TokenResposta> entregarTokens(PessoaEntity pessoa) {
        String accessToken = accessTokenService.criar(pessoa);
        ResponseCookie cookie = refreshTokenService.criarCookie(pessoa);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new TokenResposta(accessToken));
    }
}
