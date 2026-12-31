package com.example.backend.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

@Data
@ToString(exclude = "refreshToken")
@Schema(description = "Datos para actualizar tokens")
public class RefreshTokenRequest {
    @Schema(description = "Token para renovar el acceso", example = "eyJhbGciOiJIUzI1NiJ9...")
    @NotBlank(message = "El refresh token es obligatorio")
    private String refreshToken;
}
