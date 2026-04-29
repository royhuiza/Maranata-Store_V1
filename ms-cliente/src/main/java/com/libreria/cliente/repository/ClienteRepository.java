package com.libreria.cliente.repository;

import com.libreria.cliente.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, UUID> {
    Optional<Cliente> findByNumeroDocumento(String numeroDocumento);
    Optional<Cliente> findByEmail(String email);
    List<Cliente>     findByActivoTrue();
    boolean           existsByNumeroDocumento(String numeroDocumento);
    boolean           existsByEmail(String email);
}