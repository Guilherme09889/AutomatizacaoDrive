package com.example.demo.security;

import com.example.demo.Utils.UtilsClass;
import com.example.demo.controller.data.pessoas.AdminEntity;
import com.example.demo.controller.data.pessoas.PessoaEntity;
import com.example.demo.controller.data.pessoas.UserEntity;
import com.example.demo.repository.PessoasRepository;
import com.example.demo.repository.UsersRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

// O QUE FAZ: confere o email e a senha digitados na tela de login.
// Procura primeiro nos admins e depois nos usuários. Se a senha bater,
// devolve um CustomAuthentication. Se não, recusa o login.
//
// POR QUE: o Spring não sabe que as nossas pessoas ficam em duas tabelas,
// então nós ensinamos a ele onde procurar e como comparar a senha.
@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final PessoasRepository pessoasRepository;
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomAuthenticationProvider(PessoasRepository pessoasRepository,
                                        UsersRepository usersRepository, PasswordEncoder passwordEncoder) {
        this.pessoasRepository = pessoasRepository;
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public @Nullable Authentication authenticate(Authentication authentication)
            throws AuthenticationException {

        String email = authentication.getName();
        String senhaDigitada = authentication.getCredentials().toString();

        String emailNormalizado = UtilsClass.normalizarEmail(email);


        Optional<AdminEntity> adminEncontrado = pessoasRepository.findByEmail(emailNormalizado);
        if(adminEncontrado.isPresent()){
            PessoaEntity admin = adminEncontrado.get();

            String senhaCriptografada = admin.getSenha();

            boolean senhaBatem = passwordEncoder.matches(senhaDigitada, senhaCriptografada);
            if(senhaBatem){
                return new CustomAuthentication(admin, FactorGrantedAuthority.PASSWORD_AUTHORITY);
            }

        } else {
            Optional<UserEntity> userEncontrado = usersRepository.findByEmail(emailNormalizado);
            if(userEncontrado.isEmpty()){
                throw new BadCredentialsException("Email ou senha incorretos!");
            }
            UserEntity user = userEncontrado.get();

            String senhaCriptografada = user.getSenha();

            boolean senhaBatem = passwordEncoder.matches(senhaDigitada, senhaCriptografada);
            if(senhaBatem){
                return new CustomAuthentication(user, FactorGrantedAuthority.PASSWORD_AUTHORITY);
            }

        }

        throw new BadCredentialsException("Email ou senha incorretos!");
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.isAssignableFrom(UsernamePasswordAuthenticationToken.class);
    }
}
