package com.libreria.cliente.controller;

import com.libreria.cliente.dto.ClienteRequest;
import com.libreria.cliente.dto.ClienteResponse;
import com.libreria.cliente.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @PostMapping
    public ResponseEntity<ClienteResponse> createCliente(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse response = clienteService.createCliente(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> updateCliente(@PathVariable Long id,
            @Valid @RequestBody ClienteRequest request) {
        ClienteResponse response = clienteService.updateCliente(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> getClienteById(@PathVariable Long id) {
        ClienteResponse response = clienteService.getClienteById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> getAllClientes() {
        List<ClienteResponse> clientes = clienteService.getAllClientes();
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/active")
    public ResponseEntity<List<ClienteResponse>> getActiveClientes() {
        List<ClienteResponse> clientes = clienteService.getActiveClientes();
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ClienteResponse>> searchClientes(@RequestParam String term) {
        List<ClienteResponse> clientes = clienteService.searchClientes(term);
        return ResponseEntity.ok(clientes);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Long id) {
        clienteService.deleteCliente(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Void> activateCliente(@PathVariable Long id) {
        clienteService.activateCliente(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateCliente(@PathVariable Long id) {
        clienteService.deactivateCliente(id);
        return ResponseEntity.ok().build();
    }
}