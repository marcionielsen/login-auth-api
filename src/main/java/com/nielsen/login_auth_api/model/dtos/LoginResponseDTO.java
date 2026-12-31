package com.nielsen.login_auth_api.model.dtos;

import lombok.Builder;
import org.springframework.http.HttpStatus;

@Builder
public record LoginResponseDTO(String message, HttpStatus statusCode, String dataHora, String nome, String token) {
}
