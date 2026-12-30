package com.example.demo.repository;

import com.example.demo.data.pessoas.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {

    boolean existsByClientId(String clientId);

    Optional<ClientEntity> findByClientId(String clientId);

}
