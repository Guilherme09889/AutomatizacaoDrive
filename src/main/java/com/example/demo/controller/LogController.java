package com.example.demo.controller;

import com.example.demo.dto.log.LogResumo;
import com.example.demo.service.logService.LogService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/log")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LogResumo>> listarTodosOsAtos() {
        return ResponseEntity.ok(logService.listarTodosOsAtos());
    }

    @GetMapping("/usuario/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LogResumo>> listarAtosPorUsuario(@PathVariable Long id,
                                                                @RequestParam String tipo) {
        return ResponseEntity.ok(logService.listarAtosPorUsuario(id, tipo));
    }

}