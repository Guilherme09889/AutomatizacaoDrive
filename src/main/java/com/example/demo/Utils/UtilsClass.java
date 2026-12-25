package com.example.demo.Utils;

import java.util.regex.Pattern;

public class UtilsClass {

    private static final Pattern SENHA_PATTERN =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,}$");

    public static void validarSenha(String senha) {
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Senha não pode ser vazia");
        }
        if (!SENHA_PATTERN.matcher(senha).matches()) {
            throw new IllegalArgumentException(
                    "Senha deve ter no mínimo 8 caracteres e incluir letra maiúscula, "
                            + "letra minúscula, número e caractere especial");
        }
    }

    public static String trim(String valor) {
        return valor == null ? null : valor.trim();
    }

    public static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    public static String normalizarCpf(String cpf) {
        return cpf == null ? null : cpf.replaceAll("\\D", "");
    }

    public static String normalizarTelefone(String telefone) {
        return telefone == null ? null : telefone.replaceAll("\\D", "");
    }
}