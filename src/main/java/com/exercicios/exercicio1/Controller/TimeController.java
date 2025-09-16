package com.example.listaexerciciosrest.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.listaexerciciosrest.model.Jogador;

import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/time")
public class TimeController {

    private final List<Jogador> titulares = new ArrayList<>();
    private final List<Jogador> reservas = new ArrayList<>();

    @PostConstruct
    public void init() {
        titulares.addAll(IntStream.range(0, 11)
                .mapToObj(i -> new Jogador("Jogador " + (i + 1), "Posição " + (i + 1), 20 + i))
                .collect(Collectors.toList()));

        reservas.addAll(IntStream.range(11, 16)
                .mapToObj(i -> new Jogador("Reserva " + (i + 1), "Reserva", 18 + i))
                .collect(Collectors.toList()));
    }

    @GetMapping("/principal")
    public List<Jogador> getTitulares() {
        return titulares;
    }

    @GetMapping("/reservas")
    public List<Jogador> getReservas() {
        return reservas;
    }

    @PutMapping("/jogador/{posicao}")
    public ResponseEntity<String> substituirJogador(@PathVariable int posicao) {
        if (posicao < 0 || posicao >= titulares.size()) {
            return ResponseEntity.badRequest().body("Posição inválida. Use um valor entre 0 e 10.");
        }

        if (reservas.isEmpty()) {
            return ResponseEntity.status(409).body("Não há jogadores reservas para fazer a substituição."); // 409 Conflict
        }

        Jogador reservaEntra = reservas.remove(0);

        Jogador titularSai = titulares.set(posicao, reservaEntra);
        reservas.add(titularSai);

        return ResponseEntity.ok("Substituição realizada! Sai: " + titularSai.getNome() + ", Entra: " + reservaEntra.getNome());
    }
}