package com.example.demo.security;

import com.example.demo.Utils.UtilsClass;
import com.example.demo.data.pessoas.AdminEntity;
import com.example.demo.data.pessoas.PessoaEntity;
import com.example.demo.data.pessoas.UserEntity;
import com.example.demo.repository.PessoasRepository;
import com.example.demo.repository.UsersRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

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
                return new CustomAuthentication(admin);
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
                return new CustomAuthentication(user);
            }

        }

        throw new BadCredentialsException("Email ou senha incorretos!");
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.isAssignableFrom(UsernamePasswordAuthenticationToken.class);
    }
}
