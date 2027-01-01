package com.example.demo.service.loginService;

import com.example.demo.controller.data.login.RefreshTokenEntity;
import com.example.demo.controller.data.pessoas.PessoaEntity;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.service.pessoasService.BuscarPessoa;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

// O QUE FAZ: cuida do refresh token, que serve só para pedir um access token novo.
// Ele vai para o navegador dentro de um cookie.
//
// POR QUE: o access token dura pouco. Com o refresh token, a pessoa fica logada
// por 7 dias sem digitar a senha de novo, e o logout consegue cancelar o acesso.
@Service
public class RefreshTokenService {

    public static final String NOME_DO_COOKIE = "refreshToken";
    private static final Duration DURACAO = Duration.ofDays(7);

    private final RefreshTokenRepository refreshTokenRepository;
    private final BuscarPessoa buscarPessoa;
    private final boolean cookieSoEmHttps;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, BuscarPessoa buscarPessoa,
                               @Value("${login.cookie-so-em-https}") boolean cookieSoEmHttps) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.buscarPessoa = buscarPessoa;
        this.cookieSoEmHttps = cookieSoEmHttps;
    }

    @Transactional
    public ResponseCookie criarCookie(PessoaEntity pessoa) {
        Instant agora = Instant.now();
        refreshTokenRepository.apagarVencidos(agora);

        String token = UUID.randomUUID().toString();
        refreshTokenRepository.save(
                new RefreshTokenEntity(gerarHash(token), pessoa.getEmail(), agora.plus(DURACAO)));

        return montarCookie(token, DURACAO);
    }

    // Cada refresh token só funciona uma vez: ao usar, ele é apagado
    @Transactional
    public PessoaEntity usar(String token) {
        String hash = gerarHash(token);

        Optional<RefreshTokenEntity> tokenEncontrado = refreshTokenRepository.findByTokenHash(hash);
        int quantidadeApagada = refreshTokenRepository.apagarPorHash(hash);

        if (tokenEncontrado.isEmpty() || quantidadeApagada == 0) {
            throw new BadCredentialsException("Faça login novamente");
        }

        RefreshTokenEntity refreshToken = tokenEncontrado.get();
        boolean venceu = refreshToken.getExpiraEm().isBefore(Instant.now());
        Optional<PessoaEntity> pessoa = buscarPessoa.porEmail(refreshToken.getEmail());

        if (venceu || pessoa.isEmpty()) {
            throw new BadCredentialsException("Faça login novamente");
        }

        return pessoa.get();
    }

    @Transactional
    public void apagar(String token) {
        refreshTokenRepository.apagarPorHash(gerarHash(token));
    }

    // Duração zero faz o navegador apagar o cookie
    public ResponseCookie cookieVazio() {
        return montarCookie("", Duration.ZERO);
    }

    private ResponseCookie montarCookie(String valor, Duration duracao) {
        return ResponseCookie.from(NOME_DO_COOKIE, valor)
                // O JavaScript da página não consegue ler o cookie
                .httpOnly(true)
                .secure(cookieSoEmHttps)
                // O navegador não envia o cookie em chamadas feitas por outros sites
                .sameSite("Strict")
                // O cookie só é enviado para as rotas /auth
                .path("/auth")
                .maxAge(duracao)
                .build();
    }

    private String gerarHash(String token) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 não disponível", e);
        }
    }
}
