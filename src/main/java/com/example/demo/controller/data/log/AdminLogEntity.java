package com.example.demo.controller.data.log;

import com.example.demo.controller.data.pessoas.AdminEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class AdminLogEntity extends LogEntity {

    @ManyToOne
    @JoinColumn(name = "admin_id", nullable = false)
    private AdminEntity admin;

    public AdminLogEntity(String acao, LocalDateTime dataHora, AdminEntity admin) {
        super(acao, dataHora);
        this.admin = admin;
    }

    public AdminLogEntity() {
    }

    public AdminEntity getAdmin() {
        return admin;
    }
}