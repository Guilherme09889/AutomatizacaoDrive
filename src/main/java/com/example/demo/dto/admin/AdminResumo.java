package com.example.demo.dto.admin;

import com.example.demo.controller.data.pessoas.AdminEntity;

public record AdminResumo(
        Long id,
        String nome,
        String email,
        String cpf,
        String telefone,
        String role,
        boolean ativo
) {
    public AdminResumo(AdminEntity admin) {
        this(admin.getId(), admin.getNome(), admin.getEmail(), admin.getCpf(),
                admin.getTelefone(), admin.getRole().name(), admin.isAtivo());
    }
}