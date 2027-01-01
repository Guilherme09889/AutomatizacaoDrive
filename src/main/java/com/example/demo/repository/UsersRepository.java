package com.example.demo.repository;

import com.example.demo.controller.data.pessoas.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<UserEntity, Long> {

    boolean existsByEmail(String email);

    Optional<UserEntity> findByEmail(String email);

    boolean existsByTelefone(String telefone);

    Optional<UserEntity> findByCpf(String cpf);

}