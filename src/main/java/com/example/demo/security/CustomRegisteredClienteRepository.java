package com.example.demo.security;

import com.example.demo.data.pessoas.ClientEntity;
import com.example.demo.repository.ClientRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;


// O QUE FAZ: busca no nosso banco os sites (clients) que podem pedir login ao nosso sistema
// e converte cada um para o formato do Spring, o RegisteredClient.
// Exemplo: o site "meu-app" pede um token, e esta classe procura o cadastro dele.
//
// POR QUE: o Spring só entende RegisteredClient, mas nós salvamos ClientEntity.
// Esta classe faz a tradução, e assim dá para cadastrar sites novos sem mudar o código.
@Component
public class CustomRegisteredClienteRepository implements RegisteredClientRepository {

    private final ClientRepository clientRepository;
    private final TokenSettings tokenSettings;
    private final ClientSettings clientSettings;

    public CustomRegisteredClienteRepository(ClientRepository clientRepository, TokenSettings tokenSettings, ClientSettings clientSettings) {
        this.clientRepository = clientRepository;
        this.tokenSettings = tokenSettings;
        this.clientSettings = clientSettings;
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
        RegisteredClient.Builder ficha = RegisteredClient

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

                // COMO o site prova quem ele é: enviando clientId e clientSecret
                // no cabeçalho da requisição.
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)

                // Jeito 1 de conseguir um token: uma pessoa faz login pelo site.
                // Exemplo: o Bruno digita email e senha.
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)

                // Jeito 2 de conseguir um token: o site pede sozinho, sem pessoa.
                // Exemplo: um programa que roda de madrugada e gera relatórios.
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)

                .tokenSettings(tokenSettings)

                .clientSettings(clientSettings);

        // O que o site pode pedir. No banco fica tudo em um texto só, separado por espaço.
        // Exemplo: "openid profile" vira dois scopes: "openid" e "profile"
        String[] scopes = client.getScope().split("\\s+");
        for (String scope : scopes) {
            ficha.scope(scope);
        }

        // Termina a ficha e devolve o RegisteredClient pronto.
        return ficha.build();
    }
}
