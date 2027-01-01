package com.example.demo.repository;

import com.example.demo.controller.data.pessoas.AdminEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PessoasRepository extends JpaRepository<AdminEntity, Long> {

    boolean existsByEmail(String email);

    Optional<AdminEntity> findByEmail(String email);

    boolean existsByTelefone(String telefone);

    Optional<AdminEntity> findByCpf(String cpf);

}