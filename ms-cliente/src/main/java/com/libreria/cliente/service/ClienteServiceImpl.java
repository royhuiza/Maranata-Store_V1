package com.libreria.cliente.service;

import com.libreria.cliente.dto.ClienteRequest;
import com.libreria.cliente.dto.ClienteResponse;
import com.libreria.cliente.model.Cliente;
import com.libreria.cliente.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteServiceImpl implements ClienteService {

        @Autowired
        private ClienteRepository clienteRepository;

        @Override
        @Transactional
        public ClienteResponse createCliente(ClienteRequest request) {
                if (clienteRepository.existsByEmail(request.getEmail())) {
                        throw new RuntimeException("Ya existe un cliente con el email: " + request.getEmail());
                }

                Cliente cliente = new Cliente();
                cliente.setNombre(request.getNombre());
                cliente.setApellido(request.getApellido());
                cliente.setEmail(request.getEmail());
                cliente.setTelefono(request.getTelefono());
                cliente.setDireccion(request.getDireccion());
                cliente.setActivo(true);

                Cliente savedCliente = clienteRepository.save(cliente);
                return convertToResponse(savedCliente);
        }

        @Override
        @Transactional
        public ClienteResponse updateCliente(Long id, ClienteRequest request) {
                Cliente cliente = clienteRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));

                if (!cliente.getEmail().equals(request.getEmail()) &&
                                clienteRepository.existsByEmail(request.getEmail())) {
                        throw new RuntimeException("Ya existe un cliente con el email: " + request.getEmail());
                }

                cliente.setNombre(request.getNombre());
                cliente.setApellido(request.getApellido());
                cliente.setEmail(request.getEmail());
                cliente.setTelefono(request.getTelefono());
                cliente.setDireccion(request.getDireccion());

                Cliente updatedCliente = clienteRepository.save(cliente);
                return convertToResponse(updatedCliente);
        }

        @Override
        public ClienteResponse getClienteById(Long id) {
                Cliente cliente = clienteRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
                return convertToResponse(cliente);
        }

        @Override
        public List<ClienteResponse> getAllClientes() {
                return clienteRepository.findAll().stream()
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        @Override
        public List<ClienteResponse> getActiveClientes() {
                return clienteRepository.findByActivoTrue().stream()
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        @Override
        public List<ClienteResponse> searchClientes(String searchTerm) {
                return clienteRepository.findByNombreContainingOrApellidoContaining(searchTerm, searchTerm)
                                .stream()
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        @Override
        @Transactional
        public void deleteCliente(Long id) {
                if (!clienteRepository.existsById(id)) {
                        throw new RuntimeException("Cliente no encontrado con ID: " + id);
                }
                clienteRepository.deleteById(id);
        }

        @Override
        @Transactional
        public void activateCliente(Long id) {
                Cliente cliente = clienteRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
                cliente.setActivo(true);
                clienteRepository.save(cliente);
        }

        @Override
        @Transactional
        public void deactivateCliente(Long id) {
                Cliente cliente = clienteRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
                cliente.setActivo(false);
                clienteRepository.save(cliente);
        }

        private ClienteResponse convertToResponse(Cliente cliente) {
                return new ClienteResponse(
                                cliente.getId(),
                                cliente.getNombre(),
                                cliente.getApellido(),
                                cliente.getEmail(),
                                cliente.getTelefono(),
                                cliente.getDireccion(),
                                cliente.getFechaRegistro(),
                                cliente.getActivo());
        }
}