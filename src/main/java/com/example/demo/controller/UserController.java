package com.example.demo.controller;

import com.example.demo.dto.PaginaResposta;
import com.example.demo.dto.user.UserCriar;
import com.example.demo.dto.user.UserResumo;
import com.example.demo.service.pessoasService.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/criar")
    public ResponseEntity<String> criarUser(@Valid @RequestBody UserCriar userCriar) {
        return ResponseEntity.ok(userService.criarUser(userCriar));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaginaResposta<UserResumo>> listarUser(
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(userService.listarUser(pageable));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deletarUser(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(userService.deletarUser(id, authentication));
    }

}