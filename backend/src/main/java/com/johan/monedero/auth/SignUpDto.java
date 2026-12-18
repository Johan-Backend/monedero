package com.johan.monedero.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import com.johan.monedero.shared.MaxBytes;
import jakarta.validation.constraints.Size;

public record SignUpDto(
    @NotBlank(message = "El email es obligatorio")
    @Email(regexp = "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}", message = "Introduce un email válido, por ejemplo: nombre@dominio.com")
    @Size(max = 254, message = "El email no puede tener más de {max} caracteres")
    String email,
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 64, message = "La contraseña debe tener entre {min} y {max} caracteres")
    @MaxBytes(max = 72, message = "La contraseña es demasiado larga. Prueba a quitar caracteres especiales")
    String password
) {}