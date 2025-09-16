package com.example.listaexerciciosrest.model;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Livro {
    private UUID id;
    private String titulo;
    private String autor;
}