package com.example.listaexerciciosrest.dto;

import lombok.Data;

@Data
public class FilmeRequest {
    private String titulo;
    private String genero;
    private int capacidade;
}