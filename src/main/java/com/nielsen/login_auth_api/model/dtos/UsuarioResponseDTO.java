package com.nielsen.login_auth_api.model.dtos;

import lombok.Builder;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Builder
public record UsuarioResponseDTO(String message, HttpStatus statusCode, String dataHora) {
}
