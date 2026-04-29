package com.libreria.cliente.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteResponseDTO {
    private UUID          id;
    private Integer       tipoDocumentoId;
    private String        numeroDocumento;
    private String        nombres;
    private String        apellidos;
    private String        email;
    private String        telefono;
    private String        direccion;
    private Boolean       activo;
    private LocalDateTime createdAt;
}