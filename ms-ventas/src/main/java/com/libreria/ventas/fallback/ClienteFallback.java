package com.libreria.ventas.fallback;

import com.libreria.ventas.client.ClienteClient;
import com.libreria.ventas.dto.ClienteDTO;
import org.springframework.stereotype.Component;

@Component
public class ClienteFallback implements ClienteClient {
    
    @Override
    public ClienteDTO getClienteById(Long id) {
        ClienteDTO cliente = new ClienteDTO();
        cliente.setId(id);
        cliente.setNombre("Cliente no disponible");
        cliente.setApellido("");
        return cliente;
    }
}