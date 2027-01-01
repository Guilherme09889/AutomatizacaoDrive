package com.example.demo.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

// O QUE FAZ: guarda as ferramentas de senha e de token do nosso sistema.
// Exemplo: o passwordEncoder criptografa a senha, e o jwtDecoder confere um token JWT.
//
// POR QUE: as outras classes só pedem a ferramenta pronta, sem precisar saber criar.
@Configuration
public class AuthorizationServerConfiguration {

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(10);
    }

    // Lê as chaves dos arquivos da pasta "chaves". A privada assina o token e a pública confere.
    // Como as chaves são sempre as mesmas, os tokens continuam valendo se o sistema reiniciar
    @Bean
    public JWKSource<SecurityContext> jwkSource(@Value("${login.chave-privada}") RSAPrivateKey chavePrivada,
                                                @Value("${login.chave-publica}") RSAPublicKey chavePublica) {
        RSAKey rsaKey = new RSAKey.Builder(chavePublica)
                .privateKey(chavePrivada)
                .build();
        JWKSet jwkSet = new JWKSet(rsaKey);
        return new ImmutableJWKSet<>(jwkSet);
    }

    // Cria e assina os tokens
    @Bean
    public JwtEncoder jwtEncoder(JWKSource<SecurityContext> jwkSource){
        return new NimbusJwtEncoder(jwkSource);
    }

    // Confere a assinatura e a validade dos tokens
    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource){
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

    // Lê a permissão que está dentro do token.
    // Exemplo: "role": "ADMIN" vira ROLE_ADMIN, que o hasRole('ADMIN') confere
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter(){
        JwtGrantedAuthoritiesConverter leitorDePermissao = new JwtGrantedAuthoritiesConverter();
        leitorDePermissao.setAuthoritiesClaimName("role");
        leitorDePermissao.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(leitorDePermissao);
        return conversor;
    }

}
