package com.libreria.cliente.service;

import com.libreria.cliente.model.Cliente;
import com.libreria.cliente.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {

    private static final Logger logger = LoggerFactory.getLogger(ClienteServiceImpl.class);

    @Autowired
    private ClienteRepository clienteRepository;

    @Override
    public List<Cliente> listarClientes() {
        logger.info("Listando todos los clientes");
        return clienteRepository.findAll();
    }

    @Override
    public Cliente obtenerCliente(Long id) {
        logger.info("Buscando cliente con ID: {}", id);
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
    }

    @Override
    public Cliente crearCliente(Cliente cliente) {
        logger.info("Creando cliente: {}", cliente.getNombre());
        logger.info("Email: {}", cliente.getEmail());
        logger.info("Teléfono: {}", cliente.getTelefono());
        logger.info("Dirección: {}", cliente.getDireccion());

        if (cliente.getNombre() == null || cliente.getNombre().isEmpty()) {
            throw new RuntimeException("El nombre es obligatorio");
        }

        if (cliente.getEmail() == null || cliente.getEmail().isEmpty()) {
            throw new RuntimeException("El email es obligatorio");
        }

        return clienteRepository.save(cliente);
    }

    @Override
    public Cliente actualizarCliente(Long id, Cliente cliente) {
        logger.info("Actualizando cliente con ID: {}", id);
        Cliente clienteExistente = obtenerCliente(id);
        clienteExistente.setNombre(cliente.getNombre());
        clienteExistente.setEmail(cliente.getEmail());
        clienteExistente.setTelefono(cliente.getTelefono());
        clienteExistente.setDireccion(cliente.getDireccion());
        return clienteRepository.save(clienteExistente);
    }

    @Override
    public void eliminarCliente(Long id) {
        logger.info("Eliminando cliente con ID: {}", id);
        clienteRepository.deleteById(id);
    }
}