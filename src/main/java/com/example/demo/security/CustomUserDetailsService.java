package com.example.demo.security;

import com.example.demo.Utils.UtilsClass;
import com.example.demo.data.pessoas.AdminEntity;
import com.example.demo.data.pessoas.PessoaEntity;
import com.example.demo.data.RoleEntity;
import com.example.demo.data.pessoas.UserEntity;
import com.example.demo.repository.PessoasRepository;
import com.example.demo.repository.UsersRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

public class CustomUserDetailsService implements UserDetailsService {

    private final PessoasRepository pessoasRepository;
    private final UsersRepository usersRepository;

    public CustomUserDetailsService(PessoasRepository pessoasRepository, UsersRepository usersRepository) {
        this.pessoasRepository = pessoasRepository;
        this.usersRepository = usersRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        String emailNormalizado = UtilsClass.normalizarEmail(username);

        Optional<AdminEntity> adminEncontrado = pessoasRepository.findByEmail(emailNormalizado);
        if (adminEncontrado.isPresent()) {
            return construirUserDetails(adminEncontrado.get());
        }

        Optional<UserEntity> userEncontrado = usersRepository.findByEmail(emailNormalizado);
        if (userEncontrado.isPresent()) {
            return construirUserDetails(userEncontrado.get());
        }

        throw new UsernameNotFoundException("Usuário não encontrado com email: " + username);
    }

    private UserDetails construirUserDetails(PessoaEntity pessoa) {
        List<RoleEntity> roles = pessoa.getRoles();
        String[] nomesDasRoles = new String[roles.size()];
        for (int i = 0; i < roles.size(); i++) {
            nomesDasRoles[i] = roles.get(i).name();
        }

        return User.builder()
                .username(pessoa.getEmail())
                .password(pessoa.getSenha())
                .roles(nomesDasRoles)
                .build();
    }

}
