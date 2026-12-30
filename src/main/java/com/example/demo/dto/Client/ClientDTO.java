package com.example.demo.dto.Client;

import com.example.demo.Utils.UtilsClass;

public record ClientDTO(
        String clientId,
        String clientSecret,
        String redirectURI,
        String scope
) {
    public ClientDTO {
        clientId = UtilsClass.trim(clientId);
        clientSecret = UtilsClass.trim(clientSecret);
    }

    public void validarClientSecret() {
        UtilsClass.validarSenha(clientSecret);
    }
}
