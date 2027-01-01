package com.example.demo.controller.data.log;

import com.example.demo.controller.data.pessoas.UserEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class UserLogEntity extends LogEntity {

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    public UserLogEntity(String acao, LocalDateTime dataHora, UserEntity user) {
        super(acao, dataHora);
        this.user = user;
    }

    public UserLogEntity() {
    }

    public UserEntity getUser() {
        return user;
    }
}