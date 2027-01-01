package com.example.demo.controller.data.login;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class RefreshTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Guardamos só o hash. Assim, quem ler o banco não consegue usar o token
    @Column(nullable = false, unique = true)
    private String tokenHash;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private Instant expiraEm;

    public RefreshTokenEntity(String tokenHash, String email, Instant expiraEm) {
        this.tokenHash = tokenHash;
        this.email = email;
        this.expiraEm = expiraEm;
    }

    public RefreshTokenEntity() {
    }

    public String getEmail() {
        return email;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }
}
