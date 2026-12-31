package com.example.demo.config;


import com.example.demo.security.LoginSocialSucessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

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
                                                    LoginSocialSucessHandler sucessHandler)
            throws Exception{
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(Customizer.withDefaults())
                //.httpBasic(Customizer.withDefaults())

                .authorizeHttpRequests(authorize -> {

                    //Endpoints do Admin
                    authorize.requestMatchers(HttpMethod.POST, "/admin/**")
                            .permitAll();

                    //Endpoints do User
                    authorize.requestMatchers(HttpMethod.POST,"/user/**")
                            .permitAll();


                    authorize.anyRequest().authenticated();
                })

                .oauth2Login(oauth2 -> {
                    oauth2.successHandler(sucessHandler);
                })

                .build();
    }
}
