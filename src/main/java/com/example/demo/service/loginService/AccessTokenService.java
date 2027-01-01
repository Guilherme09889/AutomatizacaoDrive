package com.example.demo.service.loginService;

import com.example.demo.controller.data.pessoas.PessoaEntity;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

// O QUE FAZ: cria o access token (JWT), que o front envia em toda chamada.
// Exemplo: Authorization: Bearer eyJ...
//
// POR QUE: dura só 15 minutos. Se alguém roubar o token, ele logo para de funcionar.
@Service
public class AccessTokenService {

    private static final Duration DURACAO = Duration.ofMinutes(15);

    private final JwtEncoder jwtEncoder;

    public AccessTokenService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public String criar(PessoaEntity pessoa) {
        Instant agora = Instant.now();

        // Qualquer um consegue ler estes dados, então nunca coloque senha ou CPF aqui
        JwtClaimsSet dados = JwtClaimsSet.builder()
                .subject(pessoa.getEmail())
                .claim("role", pessoa.getRole().name())
                .issuedAt(agora)
                .expiresAt(agora.plus(DURACAO))
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(dados)).getTokenValue();
    }
}
