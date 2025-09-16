package com.example.listaexerciciosrest.dto;

import java.util.UUID;

import lombok.Data;

@Data
public class EmprestimoRequest {
    private UUID livroId;
    private UUID usuarioId;
}