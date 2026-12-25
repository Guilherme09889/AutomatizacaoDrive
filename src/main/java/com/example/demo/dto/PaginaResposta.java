package com.example.demo.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaResposta<T>(
        List<T> conteudo,
        int paginaAtual,
        int tamanhoPagina,
        long totalElementos,
        int totalPaginas,
        boolean ultima
) {
    public static <T> PaginaResposta<T> de(Page<T> pagina) {
        return new PaginaResposta<>(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isLast()
        );
    }
}