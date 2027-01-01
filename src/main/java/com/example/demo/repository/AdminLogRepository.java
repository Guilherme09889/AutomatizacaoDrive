package com.example.demo.repository;

import com.example.demo.controller.data.log.AdminLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdminLogRepository extends JpaRepository<AdminLogEntity, Long> {

    List<AdminLogEntity> findByAdminId(Long adminId);

}