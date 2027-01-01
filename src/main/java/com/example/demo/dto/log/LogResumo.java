package com.example.demo.dto.log;

import com.example.demo.controller.data.log.AdminLogEntity;
import com.example.demo.controller.data.log.UserLogEntity;

import java.time.LocalDateTime;

public record LogResumo(
        Long id,
        String tipoAutor,
        Long autorId,
        String autorNome,
        String acao,
        LocalDateTime dataHora
) {
    public LogResumo(AdminLogEntity log) {
        this(log.getId(), "ADMIN", log.getAdmin().getId(), log.getAdmin().getNome(),
                log.getAcao(), log.getDataHora());
    }

    public LogResumo(UserLogEntity log) {
        this(log.getId(), "USER", log.getUser().getId(), log.getUser().getNome(),
                log.getAcao(), log.getDataHora());
    }
}