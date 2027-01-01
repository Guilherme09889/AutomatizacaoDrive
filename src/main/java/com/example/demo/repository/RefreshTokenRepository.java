package com.example.demo.repository;

import com.example.demo.controller.data.login.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    // Devolve quantas linhas apagou. Exemplo: 0 quando o token já tinha sido usado
    @Modifying
    @Query("delete from RefreshTokenEntity r where r.tokenHash = :tokenHash")
    int apagarPorHash(String tokenHash);

    @Modifying
    @Query("delete from RefreshTokenEntity r where r.expiraEm < :agora")
    void apagarVencidos(Instant agora);

}
