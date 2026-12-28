package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TesteGoogleController {

    @GetMapping("/teste-google")
    public String testeGoogle(Authentication authentication) {
        String nome = authentication.getName(); // breakpoint aqui
        return "Logado: " + nome;
    }
}
