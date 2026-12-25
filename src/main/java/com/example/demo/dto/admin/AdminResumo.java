package com.example.demo.dto.admin;

import com.example.demo.data.pessoas.AdminEntity;
import com.example.demo.data.RoleEntity;

import java.util.ArrayList;
import java.util.List;

public record AdminResumo(
        Long id,
        String nome,
        String email,
        String cpf,
        String telefone,
        List<String> roles,
        boolean ativo
) {
    public AdminResumo(AdminEntity admin) {
        this(admin.getId(), admin.getNome(), admin.getEmail(), admin.getCpf(),
                admin.getTelefone(), nomesDasRoles(admin.getRoles()), admin.isAtivo());
    }

    private static List<String> nomesDasRoles(List<RoleEntity> roles) {
        List<String> nomes = new ArrayList<>();
        for (RoleEntity role : roles) {
            nomes.add(role.name());
        }
        return nomes;
    }
}