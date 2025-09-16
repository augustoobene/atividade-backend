package com.example.listaexerciciosrest.controller;

import com.example.listaexerciciosrest.dto.FilmeRequest;
import com.example.listaexerciciosrest.dto.FilmeUpdateRequest;
import com.example.listaexerciciosrest.model.Filme;
import com.example.listaexerciciosrest.model.Ingresso;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/filmes")
public class FilmeController {

    private final Map<UUID, Filme> filmes = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        Filme filme1 = new Filme("A Origem", "Ficção Científica", 150);
        filmes.put(filme1.getId(), filme1);
    }

    @GetMapping
    public Collection<Filme> getFilmes() {
        return filmes.values();
    }

    @PostMapping
    public ResponseEntity<Filme> criarFilme(@RequestBody FilmeRequest request) {
        Filme novoFilme = new Filme(request.getTitulo(), request.getGenero(), request.getCapacidade());
        filmes.put(novoFilme.getId(), novoFilme);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoFilme);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Filme> atualizarFilme(@PathVariable UUID id, @RequestBody FilmeUpdateRequest request) {
        Filme filme = filmes.get(id);
        if (filme == null) {
            return ResponseEntity.notFound().build();
        }
        filme.setTitulo(request.getTitulo());
        filme.setGenero(request.getGenero());
        return ResponseEntity.ok(filme);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarFilme(@PathVariable UUID id) {
        if (filmes.remove(id) == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/ingressos")
    public ResponseEntity<?> comprarIngresso(@PathVariable UUID id) {
        Filme filme = filmes.get(id);
        if (filme == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Filme não encontrado.");
        }

        if (filme.getAssentosOcupados() >= filme.getCapacidade()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Sessão lotada.");
        }

        filme.setAssentosOcupados(filme.getAssentosOcupados() + 1);
        Ingresso novoIngresso = new Ingresso(UUID.randomUUID(), id, filme.getAssentosOcupados());
        filme.getIngressosComprados().add(novoIngresso);

        return ResponseEntity.status(HttpStatus.CREATED).body(novoIngresso);
    }

    @DeleteMapping("/{id}/ingressos/{ingressoId}")
    public ResponseEntity<Void> devolverIngresso(@PathVariable UUID id, @PathVariable UUID ingressoId) {
        Filme filme = filmes.get(id);
        if (filme == null) {
            return ResponseEntity.notFound().build();
        }

        boolean removed = filme.getIngressosComprados().removeIf(ingresso -> ingresso.getIngressoId().equals(ingressoId));

        if (removed) {
            filme.setAssentosOcupados(filme.getAssentosOcupados() - 1);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}