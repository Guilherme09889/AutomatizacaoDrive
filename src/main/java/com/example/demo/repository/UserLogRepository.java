package com.example.demo.repository;

import com.example.demo.data.log.UserLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserLogRepository extends JpaRepository<UserLogEntity, Long> {

    List<UserLogEntity> findByUserId(Long userId);

}