package com.example.listaexerciciosrest.model;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Ingresso {
    private UUID ingressoId;
    private UUID filmeId;
    private int assentoNumero;
}