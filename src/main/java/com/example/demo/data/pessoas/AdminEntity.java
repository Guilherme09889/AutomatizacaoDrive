package com.example.demo.data.pessoas;

import com.example.demo.data.RoleEntity;
import jakarta.persistence.Entity;

@Entity
public class AdminEntity extends PessoaEntity {

    public AdminEntity(Long id, String nome, String email, String cpf,
                       String senha, String telefone, RoleEntity role, boolean ativo)
    {
        super(id, nome, email, cpf, senha, telefone, role, ativo);
    }

    public AdminEntity() {
    }
}