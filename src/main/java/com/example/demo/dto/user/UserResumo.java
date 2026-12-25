package com.example.demo.dto.user;

import com.example.demo.data.RoleEntity;
import com.example.demo.data.pessoas.UserEntity;

import java.util.ArrayList;
import java.util.List;

public record UserResumo(
        Long id,
        String nome,
        String email,
        String cpf,
        String telefone,
        List<String> roles,
        boolean ativo
) {
    public UserResumo(UserEntity user) {
        this(user.getId(), user.getNome(), user.getEmail(), user.getCpf(),
                user.getTelefone(), nomesDasRoles(user.getRoles()), user.isAtivo());
    }

    private static List<String> nomesDasRoles(List<RoleEntity> roles) {
        List<String> nomes = new ArrayList<>();
        for (RoleEntity role : roles) {
            nomes.add(role.name());
        }
        return nomes;
    }
}