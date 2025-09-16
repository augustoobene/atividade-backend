package com.example.listaexerciciosrest.model;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;

@Data
public class Tweet {
    private UUID tweetId;
    private String mensagem;
    private boolean editado;
    private LocalDateTime dataCriacao;

    public Tweet(String mensagem) {
        this.tweetId = UUID.randomUUID();
        this.mensagem = mensagem;
        this.editado = false;
        this.dataCriacao = LocalDateTime.now();
    }
}