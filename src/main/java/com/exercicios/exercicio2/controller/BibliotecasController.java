package com.example.listaexerciciosrest.controller;

import com.example.listaexerciciosrest.dto.EmprestimoRequest;
import com.example.listaexerciciosrest.model.Emprestimo;
import com.example.listaexerciciosrest.model.Livro;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/biblioteca")
public class BibliotecaController {

    private final List<Livro> livrosDisponiveis = new CopyOnWriteArrayList<>(); // Thread-safe para modificações
    private final List<Emprestimo> emprestimosAtivos = new CopyOnWriteArrayList<>();

    @PostConstruct
    public void init() {
        livrosDisponiveis.add(new Livro(UUID.randomUUID(), "O Senhor dos Anéis", "J.R.R. Tolkien"));
        livrosDisponiveis.add(new Livro(UUID.randomUUID(), "Dom Quixote", "Miguel de Cervantes"));
        livrosDisponiveis.add(new Livro(UUID.randomUUID(), "1984", "George Orwell"));
    }

    @GetMapping("/livros")
    public List<Livro> getLivrosDisponiveis() {
        return livrosDisponiveis;
    }

    @GetMapping("/emprestados")
    public List<Emprestimo> getEmprestimosAtivos() {
        return emprestimosAtivos;
    }

    @PostMapping("/emprestados")
    public ResponseEntity<Emprestimo> criarEmprestimo(@RequestBody EmprestimoRequest request) {
        Optional<Livro> livroParaEmprestar = livrosDisponiveis.stream()
                .filter(livro -> livro.getId().equals(request.getLivroId()))
                .findFirst();

        if (livroParaEmprestar.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Livro livro = livroParaEmprestar.get();
        livrosDisponiveis.remove(livro);

        Emprestimo novoEmprestimo = new Emprestimo(livro.getId(), request.getUsuarioId(), livro);
        emprestimosAtivos.add(novoEmprestimo);

        return ResponseEntity.status(HttpStatus.CREATED).body(novoEmprestimo);
    }

    @DeleteMapping("/emprestados/{emprestimoId}")
    public ResponseEntity<Void> devolverLivro(@PathVariable UUID emprestimoId) {
        Optional<Emprestimo> emprestimoParaDevolver = emprestimosAtivos.stream()
                .filter(e -> e.getEmprestimoId().equals(emprestimoId))
                .findFirst();

        if (emprestimoParaDevolver.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Emprestimo emprestimo = emprestimoParaDevolver.get();
        emprestimosAtivos.remove(emprestimo);
        livrosDisponiveis.add(emprestimo.getLivro());

        return ResponseEntity.noContent().build(); // 204 No Content
    }
}