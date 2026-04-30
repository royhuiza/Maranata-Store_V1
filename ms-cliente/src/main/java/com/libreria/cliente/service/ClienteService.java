package com.libreria.cliente.service;

import com.libreria.cliente.dto.ClienteRequest;
import com.libreria.cliente.dto.ClienteResponse;

import java.util.List;

public interface ClienteService {
    ClienteResponse createCliente(ClienteRequest request);

    ClienteResponse updateCliente(Long id, ClienteRequest request);

    ClienteResponse getClienteById(Long id);

    List<ClienteResponse> getAllClientes();

    List<ClienteResponse> getActiveClientes();

    List<ClienteResponse> searchClientes(String searchTerm);

    void deleteCliente(Long id);

    void activateCliente(Long id);

    void deactivateCliente(Long id);
}