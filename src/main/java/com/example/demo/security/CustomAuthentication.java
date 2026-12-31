package com.example.demo.security;

import com.example.demo.data.pessoas.PessoaEntity;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

// O QUE FAZ: é o "crachá" de quem está logado. Guarda a pessoa do nosso banco
// e informa ao Spring o email e a permissão dela.
// Exemplo: um admin recebe a permissão ROLE_ADMIN, que o hasRole('ADMIN') confere.
//
// POR QUE: o Spring não conhece a nossa PessoaEntity. Com esta classe, o login por senha
// e o login com Google terminam com o mesmo crachá, e o resto do código não precisa
// saber por qual dos dois a pessoa entrou.
public class CustomAuthentication implements Authentication {

    private final PessoaEntity user;

    // Guarda COMO e QUANDO a pessoa fez login. Exemplo: com senha, às 14:30
    private final FactorGrantedAuthority formaDeLogin;

    public CustomAuthentication(PessoaEntity user, String tipoDeLogin) {
        this.user = user;

        // O fromAuthority anota a hora atual. O OIDC precisa dessa hora
        // para montar o id_token, e sem ela a rota /oauth2/token dá erro 500
        this.formaDeLogin = FactorGrantedAuthority.fromAuthority(tipoDeLogin);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String nomeDaPermissao = "ROLE_" + user.getRole().name();
        SimpleGrantedAuthority permissao = new SimpleGrantedAuthority(nomeDaPermissao);
        return List.of(permissao, formaDeLogin);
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
