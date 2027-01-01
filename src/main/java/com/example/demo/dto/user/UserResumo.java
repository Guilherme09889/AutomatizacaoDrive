package com.example.demo.dto.user;

import com.example.demo.controller.data.pessoas.UserEntity;

public record UserResumo(
        Long id,
        String nome,
        String email,
        String cpf,
        String telefone,
        String role,
        boolean ativo
) {
    public UserResumo(UserEntity user) {
        this(user.getId(), user.getNome(), user.getEmail(), user.getCpf(),
                user.getTelefone(), user.getRole().name(), user.isAtivo());
    }
}