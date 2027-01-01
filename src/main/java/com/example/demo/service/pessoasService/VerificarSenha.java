package com.example.demo.service.pessoasService;

import com.example.demo.controller.data.pessoas.AdminEntity;
import com.example.demo.controller.data.pessoas.UserEntity;
import com.example.demo.repository.PessoasRepository;
import com.example.demo.repository.UsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VerificarSenha {

    private final PessoasRepository pessoasRepository;
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    public VerificarSenha(PessoasRepository pessoasRepository, UsersRepository usersRepository,
                           PasswordEncoder passwordEncoder) {
        this.pessoasRepository = pessoasRepository;
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean senhaJaCadastrada(String senhaCrua) {
        List<AdminEntity> admins = pessoasRepository.findAll();
        for (AdminEntity admin : admins) {
            boolean senhaIgual = passwordEncoder.matches(senhaCrua, admin.getSenha());
            if (senhaIgual) {
                return true;
            }
        }

        List<UserEntity> users = usersRepository.findAll();
        for (UserEntity user : users) {
            boolean senhaIgual = passwordEncoder.matches(senhaCrua, user.getSenha());
            if (senhaIgual) {
                return true;
            }
        }

        return false;
    }

}