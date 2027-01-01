package com.example.demo.service.pessoasService;

import com.example.demo.Utils.UtilsClass;
import com.example.demo.controller.data.pessoas.AdminEntity;
import com.example.demo.controller.data.pessoas.PessoaEntity;
import com.example.demo.controller.data.pessoas.UserEntity;
import com.example.demo.repository.PessoasRepository;
import com.example.demo.repository.UsersRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

// O QUE FAZ: procura uma pessoa pelo email, primeiro nos admins e depois nos usuários.
//
// POR QUE: as pessoas ficam em duas tabelas, e assim quem precisa de uma pessoa
// não repete essa busca dupla.
@Component
public class BuscarPessoa {

    private final PessoasRepository pessoasRepository;
    private final UsersRepository usersRepository;

    public BuscarPessoa(PessoasRepository pessoasRepository, UsersRepository usersRepository) {
        this.pessoasRepository = pessoasRepository;
        this.usersRepository = usersRepository;
    }

    public Optional<PessoaEntity> porEmail(String email) {
        String emailNormalizado = UtilsClass.normalizarEmail(email);

        Optional<AdminEntity> admin = pessoasRepository.findByEmail(emailNormalizado);
        if (admin.isPresent()) {
            return Optional.of(admin.get());
        }

        Optional<UserEntity> user = usersRepository.findByEmail(emailNormalizado);
        if (user.isPresent()) {
            return Optional.of(user.get());
        }

        return Optional.empty();
    }
}
