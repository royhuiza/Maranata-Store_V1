package com.libreria.cliente.service;

import com.libreria.cliente.dto.ClienteDTO;
import com.libreria.cliente.dto.ClienteResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ClienteService {
    ClienteResponseDTO       crear(ClienteDTO dto);
    ClienteResponseDTO       obtenerPorId(UUID id);
    ClienteResponseDTO       obtenerPorDocumento(String documento);
    List<ClienteResponseDTO> listarActivos();
    ClienteResponseDTO       actualizar(UUID id, ClienteDTO dto);
    void                     eliminar(UUID id);
}