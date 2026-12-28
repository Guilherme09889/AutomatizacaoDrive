package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;

/**
 * Observação importante sobre o "exclude" abaixo:
 * <p>
 * O pom.xml ainda tem a dependência spring-boot-starter-security no classpath (ela foi
 * mantida de propósito, mesmo sem nenhum código usando Spring Security agora). O problema é
 * que o Spring Boot é "mágico": só de enxergar essa dependência presente, ele tentaria ligar
 * sozinho uma segurança padrão em toda a aplicação — travando todas as rotas atrás de um
 * login HTTP Basic, com usuário "user" e uma senha aleatória impressa no console a cada
 * start.
 * <p>
 * Como a ideia aqui é a aplicação se comportar como se Spring Security nem existisse (mesmo
 * com a dependência presente), desligamos explicitamente essas quatro auto-configurações.
 * Sem elas, nenhum filtro de segurança é registrado e todas as rotas ficam livres, exatamente
 * como seriam numa aplicação Spring Boot comum, sem Spring Security.
 */
@SpringBootApplication(exclude = {
        SecurityAutoConfiguration.class,
        UserDetailsServiceAutoConfiguration.class,
        SecurityFilterAutoConfiguration.class,
        ServletWebSecurityAutoConfiguration.class
})
public class

Demo2Application {

    public static void main(String[] args) {
        SpringApplication.run(Demo2Application.class, args);
    }

}