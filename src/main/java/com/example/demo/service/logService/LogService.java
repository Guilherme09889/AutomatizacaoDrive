package com.example.demo.service.logService;

import com.example.demo.controller.data.pessoas.AdminEntity;
import com.example.demo.controller.data.pessoas.UserEntity;
import com.example.demo.controller.data.log.AdminLogEntity;
import com.example.demo.controller.data.log.UserLogEntity;
import com.example.demo.dto.log.LogResumo;
import com.example.demo.repository.AdminLogRepository;
import com.example.demo.repository.PessoasRepository;
import com.example.demo.repository.UserLogRepository;
import com.example.demo.repository.UsersRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class LogService {

    private final PessoasRepository pessoasRepository;
    private final AdminLogRepository adminLogRepository;
    private final UsersRepository usersRepository;
    private final UserLogRepository userLogRepository;

    public LogService(PessoasRepository pessoasRepository, AdminLogRepository adminLogRepository,
                       UsersRepository usersRepository, UserLogRepository userLogRepository) {
        this.pessoasRepository = pessoasRepository;
        this.adminLogRepository = adminLogRepository;
        this.usersRepository = usersRepository;
        this.userLogRepository = userLogRepository;
    }

    @Transactional
    public void registrarAdmin(String acao, Authentication authentication) {
        Optional<AdminEntity> autorAdmin = pessoasRepository.findByEmail(authentication.getName());
        if (autorAdmin.isPresent()) {
            AdminLogEntity log = new AdminLogEntity(acao, LocalDateTime.now(), autorAdmin.get());
            adminLogRepository.save(log);
        }
    }


    @Transactional
    public void registrarUser(String acao, Authentication authentication) {
        Optional<UserEntity> autorUser = usersRepository.findByEmail(authentication.getName());
        if (autorUser.isPresent()) {
            UserLogEntity log = new UserLogEntity(acao, LocalDateTime.now(), autorUser.get());
            userLogRepository.save(log);
        }
    }

    @Transactional(readOnly = true)
    public List<LogResumo> listarTodosOsAtos() {
        List<LogResumo> atos = new ArrayList<>();

        List<AdminLogEntity> logsDeAdmin = adminLogRepository.findAll();
        for (AdminLogEntity log : logsDeAdmin) {
            atos.add(new LogResumo(log));
        }

        List<UserLogEntity> logsDeUser = userLogRepository.findAll();
        for (UserLogEntity log : logsDeUser) {
            atos.add(new LogResumo(log));
        }

        Collections.sort(atos, new OrdenarPorDataHoraDescrescente());

        return atos;
    }

    @Transactional(readOnly = true)
    public List<LogResumo> listarAtosPorUsuario(Long id, String tipoAutor) {
        if (tipoAutor == null || tipoAutor.isBlank()) {
            throw new IllegalArgumentException("Tipo do autor não pode ser vazio");
        }

        String tipoNormalizado = tipoAutor.trim().toUpperCase();
        List<LogResumo> atos = new ArrayList<>();

        if (tipoNormalizado.equals("ADMIN")) {
            List<AdminLogEntity> logsDeAdmin = adminLogRepository.findByAdminId(id);
            for (AdminLogEntity log : logsDeAdmin) {
                atos.add(new LogResumo(log));
            }
        } else if (tipoNormalizado.equals("USER")) {
            List<UserLogEntity> logsDeUser = userLogRepository.findByUserId(id);
            for (UserLogEntity log : logsDeUser) {
                atos.add(new LogResumo(log));
            }
        } else {
            throw new IllegalArgumentException("Tipo de autor inválido: " + tipoAutor + ". Valores aceitos: ADMIN, USER");
        }

        Collections.sort(atos, new OrdenarPorDataHoraDescrescente());

        return atos;
    }

}