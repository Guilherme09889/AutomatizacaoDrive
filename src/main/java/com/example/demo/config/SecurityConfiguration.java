package com.example.demo.config;


import com.example.demo.security.LoginSocialSucessHandler;
import com.example.demo.security.SemLoginEntryPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// O QUE FAZ: define as regras de acesso do nosso sistema: quais rotas são livres,
// quais exigem login e como a pessoa pode entrar (email e senha, ou Google).
// Exemplo: POST /user/criar é livre, mas GET /user exige login.
//
// POR QUE: as regras gerais ficam em um lugar só, e uma rota nova já nasce protegida,
// porque tudo que não foi liberado aqui exige login.
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain (HttpSecurity http,
                                                    LoginSocialSucessHandler sucessHandler,
                                                    SemLoginEntryPoint semLoginEntryPoint,
                                                    @Value("${login.url-do-front}") String urlDoFront)
            throws Exception{
        return http
                .csrf(AbstractHttpConfigurer::disable)

                // Usa as regras do corsConfigurationSource, logo abaixo
                .cors(Customizer.withDefaults())

                // O login não fica guardado em sessão: quem prova o login é o token
                .sessionManagement(sessao -> {
                    sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
                })

                .authorizeHttpRequests(authorize -> {

                    //Endpoints de login
                    authorize.requestMatchers(HttpMethod.POST, "/auth/login", "/auth/refresh", "/auth/logout")
                            .permitAll();

                    //Endpoints do Admin
                    authorize.requestMatchers(HttpMethod.POST, "/admin/**")
                            .permitAll();

                    //Endpoints do User
                    authorize.requestMatchers(HttpMethod.POST,"/user/**")
                            .permitAll();


                    authorize.anyRequest().authenticated();
                })

                // Aceita o token enviado no cabeçalho Authorization
                .oauth2ResourceServer(servidor -> {
                    servidor.jwt(Customizer.withDefaults());
                    servidor.authenticationEntryPoint(semLoginEntryPoint);
                })

                // Login com Google. Se der errado, volta para o front com um aviso na URL
                .oauth2Login(oauth2 -> {
                    oauth2.successHandler(sucessHandler);
                    oauth2.failureUrl(urlDoFront + "?erro=google");
                })

                // Sem token, responde 401 em vez de mandar para uma tela de login
                .exceptionHandling(erros -> {
                    erros.authenticationEntryPoint(semLoginEntryPoint);
                })

                .build();
    }

    // O navegador só deixa o nosso front chamar a API se o endereço dele estiver aqui
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${login.url-do-front}") String urlDoFront) {
        CorsConfiguration regras = new CorsConfiguration();
        regras.setAllowedOrigins(List.of(urlDoFront));
        regras.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        regras.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        // Permite enviar o cookie do refresh token
        regras.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", regras);
        return source;
    }
}
