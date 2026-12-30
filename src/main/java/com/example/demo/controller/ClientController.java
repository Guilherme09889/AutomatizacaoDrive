package com.example.demo.controller;

import com.example.demo.dto.Client.ClientDTO;
import com.example.demo.service.client.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/client")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping("/criar")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<String> criarClient(@RequestBody ClientDTO clientDTO) {
        try {
            return ResponseEntity.ok(clientService.save(clientDTO));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erro ao criar client: " + e.getMessage());
        }
    }

    @GetMapping("/{clientId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> obterClientID(@PathVariable String clientId) {
        try {
            return ResponseEntity.ok(clientService.obterClientID(clientId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erro ao buscar client: " + e.getMessage());
        }
    }

}
