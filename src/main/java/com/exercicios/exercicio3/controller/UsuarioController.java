package com.example.listaexerciciosrest.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.listaexerciciosrest.dto.TweetRequest;
import com.example.listaexerciciosrest.dto.TweetUpdateRequest;
import com.example.listaexerciciosrest.model.Tweet;
import com.example.listaexerciciosrest.model.Usuario;

import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final Map<UUID, Usuario> usuarios = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        Usuario user1 = new Usuario("Alice", "alice@email.com");
        Usuario user2 = new Usuario("Bob", "bob@email.com");
        usuarios.put(user1.getId(), user1);
        usuarios.put(user2.getId(), user2);
    }

    @GetMapping
    public List<Usuario> getUsuarios() {
        return usuarios.values().stream().collect(Collectors.toList());
    }

    private Optional<Usuario> findUsuarioById(UUID id) {
        return Optional.ofNullable(usuarios.get(id));
    }

    @GetMapping("/{id}/tweets")
    public ResponseEntity<List<Tweet>> getTweetsDoUsuario(@PathVariable UUID id) {
        return findUsuarioById(id)
                .map(usuario -> ResponseEntity.ok(usuario.getTweets()))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/tweets")
    public ResponseEntity<Tweet> criarTweet(@PathVariable UUID id, @RequestBody TweetRequest request) {
        Optional<Usuario> usuarioOpt = findUsuarioById(id);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Tweet novoTweet = new Tweet(request.getMensagem());
        usuarioOpt.get().getTweets().add(novoTweet);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoTweet);
    }

    @PatchMapping("/{id}/tweets/{tweetId}")
    public ResponseEntity<Tweet> atualizarTweet(@PathVariable UUID id, @PathVariable UUID tweetId, @RequestBody TweetUpdateRequest request) {
        Optional<Usuario> usuarioOpt = findUsuarioById(id);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Optional<Tweet> tweetOpt = usuarioOpt.get().getTweets().stream()
                .filter(t -> t.getTweetId().equals(tweetId))
                .findFirst();

        if (tweetOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Tweet tweet = tweetOpt.get();
        tweet.setMensagem(request.getNovaMensagem());
        tweet.setEditado(true);
        return ResponseEntity.ok(tweet);
    }

    @DeleteMapping("/{id}/tweets/{tweetId}")
    public ResponseEntity<Void> deletarTweet(@PathVariable UUID id, @PathVariable UUID tweetId) {
        Optional<Usuario> usuarioOpt = findUsuarioById(id);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        boolean removed = usuarioOpt.get().getTweets().removeIf(t -> t.getTweetId().equals(tweetId));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}