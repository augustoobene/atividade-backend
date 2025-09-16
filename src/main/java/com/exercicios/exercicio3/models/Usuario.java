package com.example.listaexerciciosrest.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class Usuario {
    private UUID id;
    private String nome;
    private String email;
    private List<Tweet> tweets = new ArrayList<>();

    public Usuario(String nome, String email) {
        this.id = UUID.randomUUID();
        this.nome = nome;
        this.email = email;
    }
}