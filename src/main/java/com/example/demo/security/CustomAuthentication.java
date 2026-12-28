package com.example.demo.security;

import com.example.demo.data.pessoas.PessoaEntity;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

public class CustomAuthentication implements Authentication {

    private final PessoaEntity user;

    public CustomAuthentication(PessoaEntity user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String nomeDaPermissao = "ROLE_" + user.getRole().name();
        SimpleGrantedAuthority permissao = new SimpleGrantedAuthority(nomeDaPermissao);
        return List.of(permissao);
    }

    @Override
    public @Nullable Object getCredentials() {
        return user.getSenha();
    }

    @Override
    public @Nullable Object getDetails() {
        return null;
    }

    @Override
    public @Nullable Object getPrincipal() {
        return user;
    }

    @Override
    public boolean isAuthenticated() {
        return true;
    }

    @Override
    public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {

    }

    @Override
    public String getName() {
        return user.getEmail();
    }
}
