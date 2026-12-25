package com.example.demo.data.pessoas;

import com.example.demo.data.RoleEntity;
import jakarta.persistence.Entity;

import java.util.List;

@Entity
public class AdminEntity extends PessoaEntity {

    public AdminEntity(Long id, String nome, String email, String cpf,
                       String senha, String telefone, List<RoleEntity> roles, boolean ativo)
    {
        super(id, nome, email, cpf, senha, telefone, roles, ativo);
    }

    public AdminEntity() {
    }
}