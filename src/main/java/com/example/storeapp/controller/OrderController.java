package com.example.storeapp.controller;

import com.example.storeapp.model.Order;
import com.example.storeapp.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderRepository repo;
    private final WebClient webClient;

@PostMapping
    public ResponseEntity<Order> create(@RequestBody Order dto) {
        dto.setStatus("CREATED");
        Order saved = repo.save(dto);
        // Start saga by calling orchestrator async (here synchronous for simplicity)
        webClient.post()
                .uri("http://localhost:8080/sagas/start")
                .bodyValue(Map.of("orderId", saved.getId()))
                .retrieve()
                .bodyToMono(Void.class).subscribe(); // fire-and-forget
        return ResponseEntity.ok(saved);
    }

}
