package com.example.demo.data.pessoas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.UUID;

@Entity
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String clientId;

    @Column(nullable = false, unique = true)
    private String clientSecret;

    @Column(nullable = false)
    private String redirectURI;

    @Column(nullable = false)
    private String scope;

    public ClientEntity(UUID id, String clientId, String clientSecret, String redirectURI, String scope) {
        setId(id);
        setClientId(clientId);
        setClientSecret(clientSecret);
        setRedirectURI(redirectURI);
        setScope(scope);
    }

    public ClientEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("ClientId não pode ser vazio");
        }
        this.clientId = clientId.trim();
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        if (clientSecret == null || clientSecret.isBlank()) {
            throw new IllegalArgumentException("ClientSecret não pode ser vazio");
        }
        this.clientSecret = clientSecret;
    }

    public String getRedirectURI() {
        return redirectURI;
    }

    public void setRedirectURI(String redirectURI) {
        if (redirectURI == null || redirectURI.isBlank()) {
            throw new IllegalArgumentException("RedirectURI não pode ser vazia");
        }
        this.redirectURI = redirectURI.trim();
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        if (scope == null || scope.isBlank()) {
            throw new IllegalArgumentException("Scope não pode ser vazio");
        }
        this.scope = scope.trim();
    }
}
