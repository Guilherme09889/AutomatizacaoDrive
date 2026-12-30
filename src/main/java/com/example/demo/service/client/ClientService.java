package com.example.demo.service.client;

import com.example.demo.data.pessoas.ClientEntity;
import com.example.demo.dto.Client.ClientDTO;
import com.example.demo.dto.Client.ClientResumo;
import com.example.demo.repository.ClientRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecretJaCadastrado secretJaCadastrado;

    public ClientService(ClientRepository clientRepository, PasswordEncoder passwordEncoder,
                         SecretJaCadastrado secretJaCadastrado) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.secretJaCadastrado = secretJaCadastrado;
    }

    @Transactional
    public String save(ClientDTO clientDTO) {
        clientDTO.validarClientSecret();

        boolean clientIdJaCadastrado = clientRepository.existsByClientId(clientDTO.clientId());
        if (clientIdJaCadastrado) {
            throw new IllegalArgumentException("Já existe um client com esse clientId");
        }

        boolean secretRepetido = secretJaCadastrado.secretJaCadastrado(clientDTO.clientSecret());
        if (secretRepetido) {
            throw new IllegalArgumentException("Já existe um client com essa senha");
        }

        String secretCriptografado = passwordEncoder.encode(clientDTO.clientSecret());

        ClientEntity client = new ClientEntity(
                null,
                clientDTO.clientId(),
                secretCriptografado,
                clientDTO.redirectURI(),
                clientDTO.scope()
        );

        clientRepository.save(client);

        return "Client " + client.getClientId() + " criado com sucesso!";
    }

    @Transactional(readOnly = true)
    public ClientResumo obterClientID(String clientId) {
        Optional<ClientEntity> clientEncontrado = clientRepository.findByClientId(clientId);
        if (clientEncontrado.isEmpty()) {
            throw new IllegalArgumentException("Client não encontrado com clientId: " + clientId);
        }

        ClientEntity client = clientEncontrado.get();

        return new ClientResumo(client);
    }
}
