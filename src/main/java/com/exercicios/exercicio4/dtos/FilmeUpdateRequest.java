package com.example.listaexerciciosrest.dto;

import lombok.Data;

@Data
public class FilmeUpdateRequest {
    private String titulo;
    private String genero;
}