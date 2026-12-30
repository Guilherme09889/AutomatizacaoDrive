package com.example.demo.service.client;

import com.example.demo.data.pessoas.ClientEntity;
import com.example.demo.repository.ClientRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SecretJaCadastrado {

    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    public SecretJaCadastrado(ClientRepository clientRepository, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean secretJaCadastrado(String secretCru) {
        List<ClientEntity> clients = clientRepository.findAll();
        for (ClientEntity client : clients) {
            boolean secretIgual = passwordEncoder.matches(secretCru, client.getClientSecret());
            if (secretIgual) {
                return true;
            }
        }
        return false;
    }
}
