package com.example.demo.controller.data.pessoas;

import com.example.demo.controller.data.RoleEntity;
import jakarta.persistence.*;

import java.util.regex.Pattern;

@MappedSuperclass
public class PessoaEntity {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String cpf;

    @Column(nullable = false, unique = true)
    private String senha;

    @Column(nullable = false, unique = true)
    private String telefone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleEntity role;

    @Column
    private boolean ativo;

    public PessoaEntity(Long id, String nome, String email, String cpf, String senha, String telefone,
                         RoleEntity role, boolean ativo) {
        setId(id);
        setNome(nome);
        setEmail(email);
        setCpf(cpf);
        setSenha(senha);
        setTelefone(telefone);
        setRole(role);
        setAtivo(ativo);
    }

    public PessoaEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException("Id não pode ser negativo");
        }
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome não pode ser vazio");
        }
        String nomeTratado = nome.trim();
        if (nomeTratado.length() < 2 || nomeTratado.length() > 100) {
            throw new IllegalArgumentException("Nome deve ter entre 2 e 100 caracteres");
        }
        this.nome = nomeTratado;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email não pode ser vazio");
        }
        String emailTratado = email.trim().toLowerCase();
        if (emailTratado.length() > 150 || !EMAIL_PATTERN.matcher(emailTratado).matches()) {
            throw new IllegalArgumentException("Email inválido: " + email);
        }
        this.email = emailTratado;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF não pode ser vazio");
        }
        String cpfNumerico = cpf.replaceAll("\\D", "");
        if (!isCpfValido(cpfNumerico)) {
            throw new IllegalArgumentException("CPF inválido: " + cpf);
        }
        this.cpf = cpfNumerico;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("Telefone não pode ser vazio");
        }
        String telefoneNumerico = telefone.replaceAll("\\D", "");
        if (telefoneNumerico.length() < 10 || telefoneNumerico.length() > 11) {
            throw new IllegalArgumentException("Telefone inválido: " + telefone);
        }
        this.telefone = telefoneNumerico;
    }

    public RoleEntity getRole() {
        return role;
    }

    public void setRole(RoleEntity role) {
        if (role == null) {
            throw new IllegalArgumentException("Role não pode ser vazia");
        }
        this.role = role;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    private static boolean isCpfValido(String cpf) {
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }
        int[] digitos = cpf.chars().map(c -> c - '0').toArray();
        for (int verificadorIndex = 9; verificadorIndex <= 10; verificadorIndex++) {
            int soma = 0;
            for (int i = 0; i < verificadorIndex; i++) {
                soma += digitos[i] * (verificadorIndex + 1 - i);
            }
            int resto = (soma * 10) % 11;
            if (resto == 10) {
                resto = 0;
            }
            if (resto != digitos[verificadorIndex]) {
                return false;
            }
        }
        return true;
    }
}