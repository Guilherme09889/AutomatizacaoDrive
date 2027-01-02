package com.example.demo.exception;

// Usada quando o que a pessoa pediu não existe no banco. Vira o status 404.
// Exemplo: deletar o usuário de id 9, que não existe
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
