package com.example.demo.config;

import com.example.demo.data.pessoas.ClientEntity;
import com.example.demo.repository.ClientRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;


@Component
public class CustomRegisteredClienteRepository implements RegisteredClientRepository {

    private final ClientRepository clientRepository;

    public CustomRegisteredClienteRepository(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }


    @Override
    public void save(RegisteredClient registeredClient) {

    }


    @Override
    public @Nullable RegisteredClient findById(String id) {

        UUID idConvertido = UUID.fromString(id);
        Optional<ClientEntity> clientEncontrado = clientRepository.findById(idConvertido);

        if (clientEncontrado.isEmpty()) {
            return null;
        }

        return converter(clientEncontrado.get());
    }


    @Override
    public @Nullable RegisteredClient findByClientId(String clientId) {
        Optional<ClientEntity> clientEncontrado = clientRepository.findByClientId(clientId);

        if (clientEncontrado.isEmpty()) {
            return null;
        }

        return converter(clientEncontrado.get());
    }


    private RegisteredClient converter(ClientEntity client) {
        String id = client.getId().toString();

        // Aqui montamos a "ficha" do site no formato do Spring.
        // Cada linha preenche um campo da ficha com o que está salvo no banco.
        return RegisteredClient

                // Número da ficha: o id que o banco criou.
                // O Spring anota esse número no token para saber de qual site ele é.
                .withId(id)

                // Nome de login do site. Exemplo: meu-app
                .clientId(client.getClientId())

                // Senha do site, já criptografada.
                // O Spring compara com a senha que o site enviar.
                .clientSecret(client.getClientSecret())

                // Endereço para onde a pessoa volta depois de fazer login.
                // Se o site pedir outro endereço, o Spring recusa.
                .redirectUri(client.getRedirectURI())

                // O que o site pode pedir. Exemplo: openid (saber quem é a pessoa)
                .scope(client.getScope())

                // COMO o site prova quem ele é: enviando clientId e clientSecret
                // no cabeçalho da requisição.
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)

                // Jeito 1 de conseguir um token: uma pessoa faz login pelo site.
                // Exemplo: o Bruno digita email e senha.
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)

                // Jeito 2 de conseguir um token: o site pede sozinho, sem pessoa.
                // Exemplo: um programa que roda de madrugada e gera relatórios.
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)

                // Termina a ficha e devolve o RegisteredClient pronto.
                .build();
    }
}
