package com.example.demo.dto.user;

import com.example.demo.Utils.UtilsClass;

public record UserCriar(
        String nome,
        String email,
        String cpf,
        String senha,
        String telefone
) {
    public UserCriar {
        senha = UtilsClass.trim(senha);
    }

    public void validarSenha() {
        UtilsClass.validarSenha(senha);
    }
}