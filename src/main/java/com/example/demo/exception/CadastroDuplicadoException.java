package com.example.demo.exception;

// Usada quando o dado já pertence a outro cadastro. Vira o status 409.
// Exemplo: criar um usuário com um email que já está em uso
public class CadastroDuplicadoException extends RuntimeException {

    public CadastroDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
