package com.libreria.cliente.service;

import com.libreria.cliente.dto.ClienteDTO;
import com.libreria.cliente.dto.ClienteResponseDTO;
import com.libreria.cliente.model.Cliente;
import com.libreria.cliente.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository repo;

    @Override
    public ClienteResponseDTO crear(ClienteDTO dto) {
        log.info("📝 Creando cliente: {}", dto.getNumeroDocumento());

        if (repo.existsByNumeroDocumento(dto.getNumeroDocumento())) {
            throw new RuntimeException(
                    "El documento ya está registrado: "
                            + dto.getNumeroDocumento());
        }

        if (dto.getEmail() != null && repo.existsByEmail(dto.getEmail())) {
            throw new RuntimeException(
                    "El email ya está registrado: " + dto.getEmail());
        }

        Cliente cliente = Cliente.builder()
                .tipoDocumentoId(dto.getTipoDocumentoId())
                .numeroDocumento(dto.getNumeroDocumento())
                .nombres(dto.getNombres())
                .apellidos(dto.getApellidos())
                .email(dto.getEmail())
                .telefono(dto.getTelefono())
                .direccion(dto.getDireccion())
                .activo(true)
                .build();

        return toDTO(repo.save(cliente));
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerPorId(UUID id) {
        return toDTO(repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerPorDocumento(String documento) {
        return toDTO(repo.findByNumeroDocumento(documento)
                .orElseThrow(() -> new RuntimeException(
                        "Cliente no encontrado con documento: " + documento)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarActivos() {
        return repo.findByActivoTrue()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ClienteResponseDTO actualizar(UUID id, ClienteDTO dto) {
        Cliente c = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado: " + id));

        c.setNombres(dto.getNombres());
        c.setApellidos(dto.getApellidos());
        c.setEmail(dto.getEmail());
        c.setTelefono(dto.getTelefono());
        c.setDireccion(dto.getDireccion());

        return toDTO(repo.save(c));
    }

    @Override
    public void eliminar(UUID id) {
        Cliente c = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado: " + id));
        c.setActivo(false);
        repo.save(c);
        log.info("🗑️ Cliente desactivado: {}", id);
    }

    private ClienteResponseDTO toDTO(Cliente c) {
        return ClienteResponseDTO.builder()
                .id(c.getId())
                .tipoDocumentoId(c.getTipoDocumentoId())
                .numeroDocumento(c.getNumeroDocumento())
                .nombres(c.getNombres())
                .apellidos(c.getApellidos())
                .email(c.getEmail())
                .telefono(c.getTelefono())
                .direccion(c.getDireccion())
                .activo(c.getActivo())
                .createdAt(c.getCreatedAt())
                .build();
    }
}