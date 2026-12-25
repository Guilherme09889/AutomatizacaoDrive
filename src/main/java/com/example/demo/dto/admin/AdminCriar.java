package com.example.demo.dto.admin;

import com.example.demo.Utils.UtilsClass;

public record AdminCriar(
        String nome,
        String email,
        String cpf,
        String senha,
        String telefone
) {
    public AdminCriar {
        senha = UtilsClass.trim(senha);
    }

    public void validarSenha() {
        UtilsClass.validarSenha(senha);
    }
}