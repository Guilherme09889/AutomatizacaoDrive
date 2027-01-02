package com.example.demo.service.pessoasService;

import com.example.demo.Utils.UtilsClass;
import com.example.demo.data.pessoas.AdminEntity;
import com.example.demo.data.RoleEntity;
import com.example.demo.dto.admin.AdminCriar;
import com.example.demo.dto.admin.AdminResumo;
import com.example.demo.dto.PaginaResposta;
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
public class AdminService {

    private static final Set<String> CAMPOS_ORDENAVEIS =
            Set.of("id", "nome", "email", "cpf", "telefone", "ativo");

    private final PessoasRepository pessoasRepository;
    private final UsersRepository usersRepository;
    private final LogService logService;
    private final PasswordEncoder passwordEncoder;
    private final VerificarSenha verificarSenha;

    public AdminService(PessoasRepository pessoasRepository, UsersRepository usersRepository,
                         LogService logService, PasswordEncoder passwordEncoder,
                         VerificarSenha verificarSenha) {
        this.pessoasRepository = pessoasRepository;
        this.usersRepository = usersRepository;
        this.logService = logService;
        this.passwordEncoder = passwordEncoder;
        this.verificarSenha = verificarSenha;
    }

    @Transactional
    public String criarAdmin(@Valid AdminCriar adminCriar){
        adminCriar.validarSenha();

        String nomeNormalizado = UtilsClass.trim(adminCriar.nome());
        String emailNormalizado = UtilsClass.normalizarEmail(adminCriar.email());
        String cpfNormalizado = UtilsClass.normalizarCpf(adminCriar.cpf());
        String telefoneNormalizado = UtilsClass.normalizarTelefone(adminCriar.telefone());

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

        boolean senhaJaCadastrada = verificarSenha.senhaJaCadastrada(adminCriar.senha());
        if (senhaJaCadastrada) {
            throw new CadastroDuplicadoException("Já existe um cadastro com essa senha");
        }

        String senhaCriptografada = passwordEncoder.encode(adminCriar.senha());

        AdminEntity admin = new AdminEntity(
                null,
                nomeNormalizado,
                emailNormalizado,
                cpfNormalizado,
                senhaCriptografada,
                telefoneNormalizado,
                RoleEntity.ADMIN,
                true
        );

        pessoasRepository.save(admin);

        return "Admin " + admin.getNome() + " criado com sucesso!";
    }

    @Transactional(readOnly = true)
    public PaginaResposta<AdminResumo> listarAdmin(Pageable pageable) {
        validarOrdenacao(pageable);

        Page<AdminEntity> paginaDeAdmins = pessoasRepository.findAll(pageable);

        List<AdminResumo> resumos = new ArrayList<>();
        for (AdminEntity admin : paginaDeAdmins) {
            AdminResumo resumo = new AdminResumo(admin);
            resumos.add(resumo);
        }

        Page<AdminResumo> pagina = new PageImpl<>(resumos, pageable, paginaDeAdmins.getTotalElements());

        return PaginaResposta.de(pagina);
    }

    @Transactional
    public String deletarAdmin(Long id, Authentication authentication) {
        Optional<AdminEntity> adminEncontrado = pessoasRepository.findById(id);
        if (adminEncontrado.isEmpty()) {
            throw new NaoEncontradoException("Admin não encontrado com id: " + id);
        }

        long quantidadeDeAdmins = pessoasRepository.count();
        if (quantidadeDeAdmins == 1) {
            throw new IllegalArgumentException("Deve haver pelo menos um admin cadastrado");
        }

        AdminEntity admin = adminEncontrado.get();

        String acao = "Admin " + admin.getNome() + " (id " + admin.getId() + ") deletado";
        logService.registrarAdmin(acao, authentication);

        pessoasRepository.delete(admin);

        return "Admin " + admin.getNome() + " deletado com sucesso!";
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
