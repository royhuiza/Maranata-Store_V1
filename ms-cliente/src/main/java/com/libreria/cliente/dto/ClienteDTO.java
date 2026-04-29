package com.libreria.cliente.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteDTO {

    @NotNull(message = "El tipo de documento es obligatorio")
    private Integer tipoDocumentoId;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 8, max = 15, message = "El documento debe tener entre 8 y 15 caracteres")
    private String numeroDocumento;

    private String nombres;
    private String apellidos;

    @Email(message = "El formato del email no es válido")
    private String email;

    private String telefono;
    private String direccion;
}