package com.example.demo.dto.login;

import com.example.demo.controller.data.pessoas.PessoaEntity;

public record PessoaLogada(
        Long id,
        String nome,
        String email,
        String role
) {
    public PessoaLogada(PessoaEntity pessoa) {
        this(pessoa.getId(), pessoa.getNome(), pessoa.getEmail(), pessoa.getRole().name());
    }
}
