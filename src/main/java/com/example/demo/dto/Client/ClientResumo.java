package com.example.demo.dto.Client;

import com.example.demo.data.pessoas.ClientEntity;

import java.util.UUID;

public record ClientResumo(
        UUID id,
        String clientId,
        String clientSecret,
        String redirectURI,
        String scope
) {
    public ClientResumo(ClientEntity client) {
        this(client.getId(), client.getClientId(), client.getClientSecret(),
                client.getRedirectURI(), client.getScope());
    }
}
