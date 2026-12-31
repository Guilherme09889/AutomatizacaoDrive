package com.example.demo.security;

import com.example.demo.data.pessoas.AdminEntity;
import com.example.demo.data.pessoas.UserEntity;
import com.example.demo.repository.PessoasRepository;
import com.example.demo.repository.UsersRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

// O QUE FAZ: roda logo depois que o login com o Google dá certo. Procura no nosso banco
// o email que o Google enviou e troca o login do Google pelo nosso CustomAuthentication.
// Exemplo: o Google confirma maria@gmail.com, e aqui vemos se ela é admin ou usuário.
//
// POR QUE: o Google confirma quem é a pessoa, mas não sabe se ela tem cadastro aqui
// nem qual é a permissão dela. Quem não tem cadastro é recusado.
@Component
public class LoginSocialSucessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final PessoasRepository pessoasRepository;
    private final UsersRepository usersRepository;

    public LoginSocialSucessHandler(PessoasRepository pessoasRepository, UsersRepository usersRepository) {
        this.pessoasRepository = pessoasRepository;
        this.usersRepository = usersRepository;
    }

    // O Spring chama este método quando o login com o Google dá certo
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        // Authentication é um tipo genérico, que serve para qualquer login.
        // O cast diz ao Java que este login veio do OAuth2
        OAuth2AuthenticationToken oAuth2AuthenticationToken =
                (OAuth2AuthenticationToken) authentication;

        // Principal é o usuário autenticado, com os dados enviados pelo Google
        OAuth2User oAuth2User = oAuth2AuthenticationToken.getPrincipal();

        // Busca o email nesses dados. Retorna null se o Google não enviar o email
        String email = oAuth2User.getAttribute("email");

        // O Google não conhece o nosso banco, então procuramos o cadastro pelo email.
        // Primeiro verificamos se é um admin
        Optional<AdminEntity> adminEncontrado = pessoasRepository.findByEmail(email);
        if(adminEncontrado.isPresent()){
            AdminEntity admin = adminEncontrado.get();
            // Troca a autenticação do Google pela nossa, feita com o cadastro do banco
            authentication = new CustomAuthentication(admin, FactorGrantedAuthority.AUTHORIZATION_CODE_AUTHORITY);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } else {
            // Se não é admin, procura entre os usuários comuns
            Optional<UserEntity> userEncontrado = usersRepository.findByEmail(email);
            if (userEncontrado.isEmpty()) {
                // Sem cadastro no sistema: encerra a sessão e recusa o login.
                // O false evita criar uma sessão nova caso não exista nenhuma
                HttpSession sessao = request.getSession(false);
                if (sessao != null) {
                    sessao.invalidate();
                }
                throw new UsernameNotFoundException("Não existe um cadastro com esse email");
            }
            UserEntity user = userEncontrado.get();
            // Mesma troca feita para o admin, agora com o usuário comum
            authentication = new CustomAuthentication(user, FactorGrantedAuthority.AUTHORIZATION_CODE_AUTHORITY);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // Redireciona para a página que a pessoa tentou acessar antes do login,
        // ou para a página padrão se não houver nenhuma
        super.onAuthenticationSuccess(request, response, authentication);

    }
}
