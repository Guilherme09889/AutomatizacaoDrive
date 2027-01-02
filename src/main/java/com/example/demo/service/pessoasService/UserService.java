package com.example.demo.service.pessoasService;

import com.example.demo.Utils.UtilsClass;
import com.example.demo.data.RoleEntity;
import com.example.demo.data.pessoas.UserEntity;
import com.example.demo.dto.PaginaResposta;
import com.example.demo.dto.user.UserCriar;
import com.example.demo.dto.user.UserResumo;
import com.example.demo.exception.CadastroDuplicadoException;
import com.example.demo.exception.NaoEncontradoException;
import com.example.demo.repository.PessoasRepository;
import com.example.demo.repository.UsersRepository;
import com.example.demo.service.logService.LogService;import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Validated
public class UserService {

    private static final Set<String> CAMPOS_ORDENAVEIS =
            Set.of("id", "nome", "email", "cpf", "telefone", "ativo");

    private final UsersRepository usersRepository;
    private final PessoasRepository pessoasRepository;
    private final LogService logService;
    private final PasswordEncoder passwordEncoder;
    private final VerificarSenha verificarSenha;

    public UserService(UsersRepository usersRepository, PessoasRepository pessoasRepository,
                        LogService logService, PasswordEncoder passwordEncoder,
                        VerificarSenha verificarSenha) {
        this.usersRepository = usersRepository;
        this.pessoasRepository = pessoasRepository;
        this.logService = logService;
        this.passwordEncoder = passwordEncoder;
        this.verificarSenha = verificarSenha;
    }

    @Transactional
    public String criarUser(@Valid UserCriar userCriar){
        userCriar.validarSenha();

        String nomeNormalizado = UtilsClass.trim(userCriar.nome());
        String emailNormalizado = UtilsClass.normalizarEmail(userCriar.email());
        String cpfNormalizado = UtilsClass.normalizarCpf(userCriar.cpf());
        String telefoneNormalizado = UtilsClass.normalizarTelefone(userCriar.telefone());

        boolean emailDeAdmin = pessoasRepository.existsByEmail(emailNormalizado);
        boolean emailDeUser = usersRepository.existsByEmail(emailNormalizado);
        if (emailDeAdmin || emailDeUser) {
            throw new CadastroDuplicadoException("Já existe um cadastro com esse email");
        }

        boolean telefoneDeAdmin = pessoasRepository.existsByTelefone(telefoneNormalizado);
        boolean telefoneDeUser = usersRepository.existsByTelefone(telefoneNormalizado);
        if (telefoneDeAdmin || telefoneDeUser) {
            throw new CadastroDuplicadoException("Já existe um cadastro com esse telefone");
        }

        boolean cpfDeAdmin = pessoasRepository.findByCpf(cpfNormalizado).isPresent();
        boolean cpfDeUser = usersRepository.findByCpf(cpfNormalizado).isPresent();
        if (cpfDeAdmin || cpfDeUser) {
            throw new CadastroDuplicadoException("Já existe um cadastro com esse cpf");
        }

        boolean senhaJaCadastrada = verificarSenha.senhaJaCadastrada(userCriar.senha());
        if (senhaJaCadastrada) {
            throw new CadastroDuplicadoException("Já existe um cadastro com essa senha");
        }

        String senhaCriptografada = passwordEncoder.encode(userCriar.senha());

        UserEntity user = new UserEntity(
                null,
                nomeNormalizado,
                emailNormalizado,
                cpfNormalizado,
                senhaCriptografada,
                telefoneNormalizado,
                RoleEntity.USER,
                true
        );

        usersRepository.save(user);

        return "Usuário " + user.getNome() + " criado com sucesso!";
    }

    @Transactional(readOnly = true)
    public PaginaResposta<UserResumo> listarUser(Pageable pageable) {
        validarOrdenacao(pageable);

        Page<UserEntity> paginaDeUsers = usersRepository.findAll(pageable);

        List<UserResumo> resumos = new ArrayList<>();
        for (UserEntity user : paginaDeUsers) {
            UserResumo resumo = new UserResumo(user);
            resumos.add(resumo);
        }

        Page<UserResumo> pagina = new PageImpl<>(resumos, pageable, paginaDeUsers.getTotalElements());

        return PaginaResposta.de(pagina);
    }

    @Transactional
    public String deletarUser(Long id, Authentication authentication) {
        Optional<UserEntity> usuarioEncontrado = usersRepository.findById(id);
        if (usuarioEncontrado.isEmpty()) {
            throw new NaoEncontradoException("Usuário não encontrado com id: " + id);
        }

        UserEntity user = usuarioEncontrado.get();

        String acao = "Usuário " + user.getNome() + " (id " + user.getId() + ") deletado";
        logService.registrarUser(acao, authentication);

        usersRepository.delete(user);

        return "Usuário " + user.getNome() + " deletado com sucesso!";
    }

    private void validarOrdenacao(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            String campo = order.getProperty();
            boolean campoPermitido = CAMPOS_ORDENAVEIS.contains(campo);

            if (!campoPermitido) {
                throw new IllegalArgumentException(
                        "Campo de ordenação inválido: " + campo
                                + ". Campos permitidos: " + CAMPOS_ORDENAVEIS);
            }
        }
    }

}