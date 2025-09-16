package com.example.listaexerciciosrest.model;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Data;

@Data
public class Emprestimo {
    private UUID emprestimoId;
    private UUID livroId;
    private UUID usuarioId;
    private LocalDate dataEmprestimo;
    
    private transient Livro livro;

    public Emprestimo(UUID livroId, UUID usuarioId, Livro livro) {
        this.emprestimoId = UUID.randomUUID();
        this.livroId = livroId;
        this.usuarioId = usuarioId;
        this.dataEmprestimo = LocalDate.now();
        this.livro = livro;
    }
}